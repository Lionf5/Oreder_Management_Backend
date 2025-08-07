package com.ordermanagement.common.constants;

public enum NotificationStatus {
    PENDING("PENDING"),
    SENT("SENT"),
    FAILED("FAILED"),
    DELIVERED("DELIVERED");
    
    private final String value;
    
    NotificationStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
} 