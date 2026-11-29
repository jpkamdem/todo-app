package com.jpkamdem.todoapp.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}