package com.ferreteria.catalog_service.dto;

import com.ferreteria.catalog_service.model.Comuna;

// Respuesta de la v1 de comunas. Incluye la región anidada porque order-service
// la lee (region.id) para validar que la comuna del despacho pertenezca a la región,
// y también regionId, que es el campo que usa el frontend.
public record ComunaConRegionDTO(
        Long id,
        String code,
        String name,
        Long regionId,
        RegionResponseDTO region,
        Boolean active,
        Integer displayOrder
) {
    public static ComunaConRegionDTO fromEntity(Comuna comuna) {
        RegionResponseDTO region = comuna.getRegion() == null ? null : RegionResponseDTO.fromEntity(comuna.getRegion());
        return new ComunaConRegionDTO(
                comuna.getId(),
                comuna.getCode(),
                comuna.getName(),
                region == null ? null : region.id(),
                region,
                comuna.getIsActive(),
                comuna.getDisplayOrder()
        );
    }
}
