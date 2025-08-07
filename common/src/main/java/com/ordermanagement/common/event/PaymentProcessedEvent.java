package com.ordermanagement.common.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentProcessedEvent {
    
    @JsonProperty("paymentId")
    private Long paymentId;
    
    @JsonProperty("orderId")
    private Long orderId;
    
    @JsonProperty("customerId")
    private String customerId;
    
    @JsonProperty("amount")
    private BigDecimal amount;
    
    @JsonProperty("status")
    private String status; // SUCCESS, FAILED
    
    @JsonProperty("transactionId")
    private String transactionId;
    
    @JsonProperty("processedAt")
    private LocalDateTime processedAt;
    
    @JsonProperty("customerEmail")
    private String customerEmail;
    
    @JsonProperty("customerName")
    private String customerName;
} 