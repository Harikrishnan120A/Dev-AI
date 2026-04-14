package com.devmind.ai.dto;

public record AiStatusResponse(
        boolean configured,
        String provider,
        String model
) {
}
