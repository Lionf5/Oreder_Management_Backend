package com.ordermanagement.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    
    @JsonProperty("id")
    private Long id;
    
    @NotBlank(message = "Recipient is required")
    @JsonProperty("recipient")
    private String recipient;
    
    @NotBlank(message = "Subject is required")
    @JsonProperty("subject")
    private String subject;
    
    @NotBlank(message = "Message is required")
    @JsonProperty("message")
    private String message;
    
    @NotNull(message = "Type is required")
    @JsonProperty("type")
    private String type; // EMAIL, SMS
    
    @JsonProperty("status")
    private String status; // SENT, FAILED, PENDING
    
    @JsonProperty("orderId")
    private Long orderId;
    
    @JsonProperty("paymentId")
    private Long paymentId;
    
    @JsonProperty("customerId")
    private String customerId;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonProperty("sentAt")
    private LocalDateTime sentAt;
    
    @JsonProperty("errorMessage")
    private String errorMessage;
} 