package com.vehiclerental.dto;

public class SuccessResponseDTO {
    private String message;
    private long timestamp;

    public SuccessResponseDTO(String message) {
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
}