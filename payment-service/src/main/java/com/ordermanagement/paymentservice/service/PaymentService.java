package com.ordermanagement.paymentservice.service;

import com.ordermanagement.common.constants.PaymentStatus;
import com.ordermanagement.common.dto.PaymentDto;
import com.ordermanagement.common.event.OrderCreatedEvent;
import com.ordermanagement.common.event.PaymentProcessedEvent;
import com.ordermanagement.paymentservice.entity.Payment;
import com.ordermanagement.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @KafkaListener(topics = "orders", groupId = "payment-service-group")
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received order created event for order ID: {}", event.getOrderId());
        
        try {
            // Create payment record
            Payment payment = new Payment();
            payment.setOrderId(event.getOrderId());
            payment.setCustomerId(event.getCustomerId());
            payment.setAmount(event.getTotalAmount());
            payment.setPaymentMethod("CREDIT_CARD"); // Default payment method
            payment.setStatus(PaymentStatus.PENDING);
            payment.setDescription("Payment for order " + event.getOrderId());
            
            payment = paymentRepository.save(payment);
            log.info("Payment record created with ID: {}", payment.getId());
            
            // Process payment (simulate payment processing)
            processPayment(payment);
            
        } catch (Exception e) {
            log.error("Error processing order created event for order ID: {}", event.getOrderId(), e);
        }
    }
    
    @Transactional
    public void processPayment(Payment payment) {
        log.info("Processing payment for order ID: {}", payment.getOrderId());
        
        try {
            // Simulate payment processing delay
            Thread.sleep(1000);
            
            // Simulate payment success (90% success rate)
            boolean paymentSuccess = Math.random() > 0.1;
            
            if (paymentSuccess) {
                payment.setStatus(PaymentStatus.SUCCESS);
                payment.setTransactionId(generateTransactionId());
                payment.setProcessedAt(LocalDateTime.now());
                log.info("Payment processed successfully for order ID: {}", payment.getOrderId());
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setProcessedAt(LocalDateTime.now());
                log.warn("Payment failed for order ID: {}", payment.getOrderId());
            }
            
            payment = paymentRepository.save(payment);
            
            // Publish payment processed event
            publishPaymentProcessedEvent(payment);
            
        } catch (Exception e) {
            log.error("Error processing payment for order ID: {}", payment.getOrderId(), e);
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
        }
    }
    
    public Optional<PaymentDto> getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public List<PaymentDto> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<PaymentDto> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<PaymentDto> getPaymentsByCustomerId(String customerId) {
        return paymentRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private void publishPaymentProcessedEvent(Payment payment) {
        try {
            PaymentProcessedEvent event = new PaymentProcessedEvent();
            event.setPaymentId(payment.getId());
            event.setOrderId(payment.getOrderId());
            event.setCustomerId(payment.getCustomerId());
            event.setAmount(payment.getAmount());
            event.setStatus(payment.getStatus().getValue());
            event.setTransactionId(payment.getTransactionId());
            event.setProcessedAt(payment.getProcessedAt());
            
            kafkaTemplate.send("payments", event);
            log.info("Payment processed event published for payment ID: {}", payment.getId());
            
        } catch (Exception e) {
            log.error("Failed to publish payment processed event for payment ID: {}", payment.getId(), e);
        }
    }
    
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private PaymentDto convertToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setOrderId(payment.getOrderId());
        dto.setCustomerId(payment.getCustomerId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus().getValue());
        dto.setTransactionId(payment.getTransactionId());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setProcessedAt(payment.getProcessedAt());
        dto.setDescription(payment.getDescription());
        return dto;
    }
} 