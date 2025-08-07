package com.ordermanagement.notificationservice.repository;

import com.ordermanagement.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByCustomerId(String customerId);
    
    List<Notification> findByOrderId(Long orderId);
    
    List<Notification> findByPaymentId(Long paymentId);
    
    List<Notification> findByStatus(String status);
    
    List<Notification> findByType(String type);
    
    @Query("SELECT n FROM Notification n WHERE n.customerId = :customerId ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsByCustomerIdOrderByCreatedAtDesc(@Param("customerId") String customerId);
    
    @Query("SELECT n FROM Notification n WHERE n.orderId = :orderId ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsByOrderIdOrderByCreatedAtDesc(@Param("orderId") Long orderId);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.customerId = :customerId")
    long countByCustomerId(@Param("customerId") String customerId);
} 