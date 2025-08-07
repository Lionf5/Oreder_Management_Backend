package com.ordermanagement.common.constants;

public class KafkaTopics {
    
    public static final String ORDERS_TOPIC = "orders";
    public static final String PAYMENTS_TOPIC = "payments";
    public static final String NOTIFICATIONS_TOPIC = "notifications";
    
    private KafkaTopics() {
        // Private constructor to prevent instantiation
    }
} 