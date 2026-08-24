package org.example.hackathon_de09.model.dto;

public record ChatRequest(
        String conversationId,
        String message
) {
}
