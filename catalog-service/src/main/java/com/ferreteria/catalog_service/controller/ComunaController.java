package com.ferreteria.catalog_service.controller;

import com.ferreteria.catalog_service.dto.ApiResponse;
import com.ferreteria.catalog_service.dto.ComunaConRegionDTO;
import com.ferreteria.catalog_service.dto.ComunaRequestDTO;
import com.ferreteria.catalog_service.service.ComunaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
// Versión 1 de la API: /v1 es la ruta versionada; la ruta sin versión se mantiene
// como alias para no romper a los clientes que ya la usan. La v2 (HATEOAS) vive en otro controller.
@RequestMapping({"/communes/v1", "/communes"})
@RequiredArgsConstructor
@Tag(name = "Comunas", description = "Gestión de comunas")
public class ComunaController {

    private final ComunaService service;

    @GetMapping
    @Operation(summary = "Listar todas las comunas activas")
    public ResponseEntity<ApiResponse<List<ComunaConRegionDTO>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAllActive().stream()
                .map(ComunaConRegionDTO::fromEntity)
                .toList()));
    }

    @GetMapping("/region/{regionId}")
    @Operation(summary = "Listar comunas por región")
    public ResponseEntity<ApiResponse<List<ComunaConRegionDTO>>> findByRegion(@Parameter(description = "ID de la región") @PathVariable Long regionId) {
        return ResponseEntity.ok(ApiResponse.ok(service.findByRegionId(regionId).stream()
                .map(ComunaConRegionDTO::fromEntity)
                .toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener comuna por ID")
    public ResponseEntity<ApiResponse<ComunaConRegionDTO>> findById(@Parameter(description = "ID de la comuna") @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(ComunaConRegionDTO.fromEntity(service.findById(id))));
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Verificar si existe una comuna")
    public ResponseEntity<Boolean> exists(@Parameter(description = "ID de la comuna") @PathVariable Long id) {
        return ResponseEntity.ok(service.existsById(id));
    }

    @PostMapping
    @Operation(summary = "Crear comuna (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ComunaConRegionDTO>> create(@Valid @RequestBody ComunaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                ComunaConRegionDTO.fromEntity(service.create(request.toEntity())), "Comuna creada"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar comuna (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ComunaConRegionDTO>> update(@Parameter(description = "ID de la comuna") @PathVariable Long id, @Valid @RequestBody ComunaRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.ok(
                ComunaConRegionDTO.fromEntity(service.update(id, request.toEntity())), "Comuna actualizada"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar comuna (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@Parameter(description = "ID de la comuna") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Comuna eliminada"));
    }
}