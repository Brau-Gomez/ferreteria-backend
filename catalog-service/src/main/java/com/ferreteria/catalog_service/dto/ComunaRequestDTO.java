package com.ferreteria.catalog_service.dto;

import com.ferreteria.catalog_service.model.Comuna;
import com.ferreteria.catalog_service.model.Region;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Datos que el cliente puede enviar para crear o editar una comuna.
// La región llega solo como id; el service la busca y valida que exista.
public record ComunaRequestDTO(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 10, message = "El código no puede exceder 10 caracteres")
        String code,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @NotNull(message = "La región es obligatoria")
        Long regionId,

        Boolean active,

        @Min(value = 0, message = "El orden no puede ser negativo")
        Integer displayOrder
) {
    public Comuna toEntity() {
        return Comuna.builder()
                .code(code)
                .name(name)
                .region(Region.builder().id(regionId).build())
                .isActive(active == null ? Boolean.TRUE : active)
                .displayOrder(displayOrder == null ? 0 : displayOrder)
                .build();
    }
}
