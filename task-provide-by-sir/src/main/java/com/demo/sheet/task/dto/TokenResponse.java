package com.demo.sheet.task.dto;

public record TokenResponse(String tokenType, String accessToken, long expiresInSeconds) {}
