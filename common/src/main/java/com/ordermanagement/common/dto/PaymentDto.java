package com.ordermanagement.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    
    @JsonProperty("id")
    private Long id;
    
    @NotNull(message = "Order ID is required")
    @JsonProperty("orderId")
    private Long orderId;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @JsonProperty("amount")
    private BigDecimal amount;
    
    @NotBlank(message = "Payment method is required")
    @JsonProperty("paymentMethod")
    private String paymentMethod;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("transactionId")
    private String transactionId;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonProperty("processedAt")
    private LocalDateTime processedAt;
    
    @JsonProperty("customerId")
    private String customerId;
    
    @JsonProperty("description")
    private String description;
} 