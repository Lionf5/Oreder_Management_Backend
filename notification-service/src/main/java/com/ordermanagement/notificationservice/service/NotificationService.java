package com.ordermanagement.notificationservice.service;

import com.ordermanagement.common.constants.NotificationStatus;
import com.ordermanagement.common.dto.NotificationDto;
import com.ordermanagement.common.event.PaymentProcessedEvent;
import com.ordermanagement.notificationservice.entity.Notification;
import com.ordermanagement.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final JavaMailSender emailSender;
    
    @KafkaListener(topics = "payments", groupId = "notification-service-group")
    public void handlePaymentProcessedEvent(PaymentProcessedEvent event) {
        log.info("Received payment processed event for payment ID: {}", event.getPaymentId());
        
        try {
            // Create notification for payment result
            Notification notification = new Notification();
            notification.setRecipient(event.getCustomerEmail());
            notification.setCustomerId(event.getCustomerId());
            notification.setPaymentId(event.getPaymentId());
            notification.setOrderId(event.getOrderId());
            notification.setType("EMAIL");
            notification.setStatus(NotificationStatus.PENDING);
            
            if ("SUCCESS".equals(event.getStatus())) {
                notification.setSubject("Payment Successful - Order #" + event.getOrderId());
                notification.setMessage(String.format(
                    "Dear %s,\n\nYour payment of $%.2f for order #%d has been processed successfully.\n\nTransaction ID: %s\n\nThank you for your purchase!\n\nBest regards,\nOrder Management Team",
                    event.getCustomerName(),
                    event.getAmount(),
                    event.getOrderId(),
                    event.getTransactionId()
                ));
            } else {
                notification.setSubject("Payment Failed - Order #" + event.getOrderId());
                notification.setMessage(String.format(
                    "Dear %s,\n\nWe're sorry, but your payment of $%.2f for order #%d could not be processed.\n\nPlease try again or contact our support team for assistance.\n\nBest regards,\nOrder Management Team",
                    event.getCustomerName(),
                    event.getAmount(),
                    event.getOrderId()
                ));
            }
            
            notification = notificationRepository.save(notification);
            log.info("Notification created with ID: {}", notification.getId());
            
            // Send notification
            sendNotification(notification);
            
        } catch (Exception e) {
            log.error("Error processing payment processed event for payment ID: {}", event.getPaymentId(), e);
        }
    }
    
    @Transactional
    public NotificationDto createNotification(NotificationDto notificationDto) {
        log.info("Creating notification for recipient: {}", notificationDto.getRecipient());
        
        Notification notification = new Notification();
        notification.setRecipient(notificationDto.getRecipient());
        notification.setSubject(notificationDto.getSubject());
        notification.setMessage(notificationDto.getMessage());
        notification.setType(notificationDto.getType());
        notification.setStatus(NotificationStatus.PENDING);
        notification.setOrderId(notificationDto.getOrderId());
        notification.setPaymentId(notificationDto.getPaymentId());
        notification.setCustomerId(notificationDto.getCustomerId());
        
        notification = notificationRepository.save(notification);
        
        // Send notification
        sendNotification(notification);
        
        return convertToDto(notification);
    }
    
    private void sendNotification(Notification notification) {
        try {
            if ("EMAIL".equals(notification.getType())) {
                sendEmail(notification);
            } else if ("SMS".equals(notification.getType())) {
                sendSMS(notification);
            }
            
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            
        } catch (Exception e) {
            log.error("Failed to send notification ID: {}", notification.getId(), e);
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }
        
        notificationRepository.save(notification);
    }
    
    private void sendEmail(Notification notification) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(notification.getRecipient());
        message.setSubject(notification.getSubject());
        message.setText(notification.getMessage());
        
        // For development, we'll just log the email instead of actually sending it
        log.info("Sending email to: {}", notification.getRecipient());
        log.info("Subject: {}", notification.getSubject());
        log.info("Message: {}", notification.getMessage());
        
        // Uncomment the following line to actually send emails
        // emailSender.send(message);
    }
    
    private void sendSMS(Notification notification) {
        // Mock SMS sending - in a real application, you would integrate with an SMS service
        log.info("Sending SMS to: {}", notification.getRecipient());
        log.info("Message: {}", notification.getMessage());
    }
    
    public Optional<NotificationDto> getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public List<NotificationDto> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<NotificationDto> getNotificationsByCustomerId(String customerId) {
        return notificationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<NotificationDto> getNotificationsByOrderId(Long orderId) {
        return notificationRepository.findByOrderId(orderId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private NotificationDto convertToDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setRecipient(notification.getRecipient());
        dto.setSubject(notification.getSubject());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setStatus(notification.getStatus().getValue());
        dto.setOrderId(notification.getOrderId());
        dto.setPaymentId(notification.getPaymentId());
        dto.setCustomerId(notification.getCustomerId());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setSentAt(notification.getSentAt());
        dto.setErrorMessage(notification.getErrorMessage());
        return dto;
    }
} 