package com.visa.management.models;

public class Message {
    private int id;
    private String applicationId;
    private String senderType;
    private String senderName;
    private String message;
    private boolean isRead;
    private String createdAt;
    private long timestampMillis; // For sorting

    public Message() {
    }

    public Message(int id, String applicationId, String senderType, String senderName, 
                   String message, boolean isRead, String createdAt) {
        this.id = id;
        this.applicationId = applicationId;
        this.senderType = senderType;
        this.senderName = senderName;
        this.message = message;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getSenderType() {
        return senderType;
    }

    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getTimestampMillis() {
        return timestampMillis;
    }
    
    public void setTimestampMillis(long timestampMillis) {
        this.timestampMillis = timestampMillis;
    }
}
