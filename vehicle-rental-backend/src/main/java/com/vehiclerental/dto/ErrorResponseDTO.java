package com.vehiclerental.dto;

public class ErrorResponseDTO {
    private String error;
    private long timestamp;

    public ErrorResponseDTO(String error) {
        this.error = error;
        this.timestamp = System.currentTimeMillis();
    }

    public String getError() { return error; }
    public long getTimestamp() { return timestamp; }
}