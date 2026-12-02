package com.ferreteria.catalog_service.dto;

import com.ferreteria.catalog_service.model.Region;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que el cliente puede enviar para crear o editar una región.
// El id, la auditoría y la versión los maneja el backend, nunca el JSON de entrada.
public record RegionRequestDTO(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 10, message = "El código no puede exceder 10 caracteres")
        String code,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        Boolean active,

        @Min(value = 0, message = "El orden no puede ser negativo")
        Integer displayOrder
) {
    public Region toEntity() {
        return Region.builder()
                .code(code)
                .name(name)
                .isActive(active == null ? Boolean.TRUE : active)
                .displayOrder(displayOrder == null ? 0 : displayOrder)
                .build();
    }
}
