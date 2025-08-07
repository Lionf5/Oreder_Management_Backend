package com.ordermanagement.orderservice.service;

import com.ordermanagement.common.constants.OrderStatus;
import com.ordermanagement.common.dto.OrderDto;
import com.ordermanagement.common.dto.OrderItemDto;
import com.ordermanagement.common.event.OrderCreatedEvent;
import com.ordermanagement.orderservice.entity.Order;
import com.ordermanagement.orderservice.entity.OrderItem;
import com.ordermanagement.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Transactional
    public OrderDto createOrder(OrderDto orderDto) {
        log.info("Creating order for customer: {}", orderDto.getCustomerId());
        
        // Create order entity
        Order order = new Order();
        order.setCustomerId(orderDto.getCustomerId());
        order.setCustomerName(orderDto.getCustomerName());
        order.setCustomerEmail(orderDto.getCustomerEmail());
        order.setShippingAddress(orderDto.getShippingAddress());
        order.setTotalAmount(orderDto.getTotalAmount());
        order.setStatus(OrderStatus.CREATED);
        
        // Save order first to get the ID
        order = orderRepository.save(order);
        
        // Create and add order items
        for (OrderItemDto itemDto : orderDto.getItems()) {
            OrderItem item = new OrderItem();
            item.setProductId(itemDto.getProductId());
            item.setProductName(itemDto.getProductName());
            item.setDescription(itemDto.getDescription());
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(itemDto.getPrice());
            item.setOrder(order);
            
            order.addItem(item);
        }
        
        // Save the complete order with items
        order = orderRepository.save(order);
        
        log.info("Order created successfully with ID: {}", order.getId());
        
        // Publish order created event
        publishOrderCreatedEvent(order);
        
        return convertToDto(order);
    }
    
    public Optional<OrderDto> getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<OrderDto> getOrdersByCustomerId(String customerId) {
        return orderRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public Optional<OrderDto> updateOrderStatus(Long id, OrderStatus status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    order = orderRepository.save(order);
                    log.info("Order {} status updated to: {}", id, status);
                    return convertToDto(order);
                });
    }
    
    private void publishOrderCreatedEvent(Order order) {
        try {
            OrderCreatedEvent event = new OrderCreatedEvent();
            event.setOrderId(order.getId());
            event.setCustomerId(order.getCustomerId());
            event.setTotalAmount(order.getTotalAmount());
            event.setCreatedAt(order.getCreatedAt());
            event.setCustomerEmail(order.getCustomerEmail());
            event.setCustomerName(order.getCustomerName());
            
            // Convert order items to event items
            List<OrderCreatedEvent.OrderItemEvent> eventItems = order.getItems().stream()
                    .map(item -> new OrderCreatedEvent.OrderItemEvent(
                            item.getProductId(),
                            item.getQuantity(),
                            item.getPrice(),
                            item.getProductName()
                    ))
                    .collect(Collectors.toList());
            event.setItems(eventItems);
            
            kafkaTemplate.send("orders", event);
            log.info("Order created event published for order ID: {}", order.getId());
            
        } catch (Exception e) {
            log.error("Failed to publish order created event for order ID: {}", order.getId(), e);
        }
    }
    
    private OrderDto convertToDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setCustomerId(order.getCustomerId());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().getValue());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        
        // Convert order items
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(this::convertToItemDto)
                .collect(Collectors.toList());
        dto.setItems(itemDtos);
        
        return dto;
    }
    
    private OrderItemDto convertToItemDto(OrderItem item) {
        OrderItemDto dto = new OrderItemDto();
        dto.setProductId(item.getProductId());
        dto.setProductName(item.getProductName());
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        return dto;
    }
} 