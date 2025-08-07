package com.ordermanagement.notificationservice.controller;

import com.ordermanagement.common.dto.NotificationDto;
import com.ordermanagement.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notification Management", description = "APIs for managing notifications")
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping
    @Operation(summary = "Create a new notification", description = "Creates and sends a new notification")
    public ResponseEntity<NotificationDto> createNotification(@Valid @RequestBody NotificationDto notificationDto) {
        log.info("Creating notification for recipient: {}", notificationDto.getRecipient());
        NotificationDto createdNotification = notificationService.createNotification(notificationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNotification);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get notification by ID", description = "Retrieves a notification by its ID")
    public ResponseEntity<NotificationDto> getNotificationById(@PathVariable Long id) {
        log.info("Fetching notification with ID: {}", id);
        return notificationService.getNotificationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    @Operation(summary = "Get all notifications", description = "Retrieves all notifications")
    public ResponseEntity<List<NotificationDto>> getAllNotifications() {
        log.info("Fetching all notifications");
        List<NotificationDto> notifications = notificationService.getAllNotifications();
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get notifications by customer ID", description = "Retrieves all notifications for a specific customer")
    public ResponseEntity<List<NotificationDto>> getNotificationsByCustomerId(@PathVariable String customerId) {
        log.info("Fetching notifications for customer: {}", customerId);
        List<NotificationDto> notifications = notificationService.getNotificationsByCustomerId(customerId);
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get notifications by order ID", description = "Retrieves all notifications for a specific order")
    public ResponseEntity<List<NotificationDto>> getNotificationsByOrderId(@PathVariable Long orderId) {
        log.info("Fetching notifications for order: {}", orderId);
        List<NotificationDto> notifications = notificationService.getNotificationsByOrderId(orderId);
        return ResponseEntity.ok(notifications);
    }
} 