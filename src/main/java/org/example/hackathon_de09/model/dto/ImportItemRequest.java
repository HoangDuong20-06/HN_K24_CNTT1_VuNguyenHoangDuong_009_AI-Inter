package org.example.hackathon_de09.model.dto;

public record ImportItemRequest(
        Long materialId,
        String materialName,
        Integer quantity
) {
}
