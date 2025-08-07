package com.ordermanagement.paymentservice.controller;

import com.ordermanagement.common.dto.PaymentDto;
import com.ordermanagement.paymentservice.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Management", description = "APIs for managing payments")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID", description = "Retrieves a payment by its ID")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable Long id) {
        log.info("Fetching payment with ID: {}", id);
        return paymentService.getPaymentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    @Operation(summary = "Get all payments", description = "Retrieves all payments")
    public ResponseEntity<List<PaymentDto>> getAllPayments() {
        log.info("Fetching all payments");
        List<PaymentDto> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payments by order ID", description = "Retrieves all payments for a specific order")
    public ResponseEntity<List<PaymentDto>> getPaymentsByOrderId(@PathVariable Long orderId) {
        log.info("Fetching payments for order: {}", orderId);
        List<PaymentDto> payments = paymentService.getPaymentsByOrderId(orderId);
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get payments by customer ID", description = "Retrieves all payments for a specific customer")
    public ResponseEntity<List<PaymentDto>> getPaymentsByCustomerId(@PathVariable String customerId) {
        log.info("Fetching payments for customer: {}", customerId);
        List<PaymentDto> payments = paymentService.getPaymentsByCustomerId(customerId);
        return ResponseEntity.ok(payments);
    }
} 