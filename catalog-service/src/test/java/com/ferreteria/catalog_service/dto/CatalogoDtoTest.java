package com.ferreteria.catalog_service.dto;

import com.ferreteria.catalog_service.model.CoberturaDespacho;
import com.ferreteria.catalog_service.model.Comuna;
import com.ferreteria.catalog_service.model.Region;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoDtoTest {

    @Test
    void laRegionNuevaQuedaActivaYEnOrdenCeroSiNoSeIndica() {
        Region region = new RegionRequestDTO("04", "Coquimbo", null, null).toEntity();

        assertNull(region.getId(), "el id lo genera la base de datos, no el cliente");
        assertEquals("04", region.getCode());
        assertEquals("Coquimbo", region.getName());
        assertTrue(region.getIsActive());
        assertEquals(0, region.getDisplayOrder());
    }

    @Test
    void laComunaNuevaLlevaSoloElIdDeSuRegion() {
        Comuna comuna = new ComunaRequestDTO("4101", "La Serena", 4L, true, 1).toEntity();

        assertNull(comuna.getId());
        assertEquals(4L, comuna.getRegion().getId());
        assertEquals("La Serena", comuna.getName());
        assertEquals(1, comuna.getDisplayOrder());
    }

    @Test
    void laRespuestaDeComunaIncluyeLaRegionAnidadaYSuId() {
        Region region = Region.builder().id(4L).code("04").name("Coquimbo").build();
        Comuna comuna = Comuna.builder().id(10L).code("4101").name("La Serena").region(region).build();

        ComunaConRegionDTO dto = ComunaConRegionDTO.fromEntity(comuna);

        assertEquals(10L, dto.id());
        assertEquals(4L, dto.regionId());
        assertEquals(4L, dto.region().id(), "order-service valida el despacho con region.id");
        assertEquals("Coquimbo", dto.region().name());
    }

    @Test
    void laRespuestaDeCoberturaExponeSoloElIdDeLaComuna() {
        Comuna comuna = Comuna.builder().id(10L).code("4101").name("La Serena").build();
        CoberturaDespacho cobertura = CoberturaDespacho.builder()
                .id(1L).comuna(comuna).isCovered(true).deliveryCost(new BigDecimal("3990")).estimatedDays(2).build();

        CoberturaDespachoResponseDTO dto = CoberturaDespachoResponseDTO.fromEntity(cobertura);

        assertEquals(10L, dto.comunaId());
        assertTrue(dto.covered());
        assertEquals(new BigDecimal("3990"), dto.deliveryCost());
    }
}
