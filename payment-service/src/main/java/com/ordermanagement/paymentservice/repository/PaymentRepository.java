package com.ordermanagement.paymentservice.repository;

import com.ordermanagement.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByOrderId(Long orderId);
    
    List<Payment> findByCustomerId(String customerId);
    
    List<Payment> findByStatus(String status);
    
    Optional<Payment> findByTransactionId(String transactionId);
    
    @Query("SELECT p FROM Payment p WHERE p.orderId = :orderId ORDER BY p.createdAt DESC")
    List<Payment> findPaymentsByOrderIdOrderByCreatedAtDesc(@Param("orderId") Long orderId);
    
    @Query("SELECT p FROM Payment p WHERE p.customerId = :customerId ORDER BY p.createdAt DESC")
    List<Payment> findPaymentsByCustomerIdOrderByCreatedAtDesc(@Param("customerId") String customerId);
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.orderId = :orderId")
    long countByOrderId(@Param("orderId") Long orderId);
} 