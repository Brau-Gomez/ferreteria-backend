package com.ferreteria.catalog_service.controller;

import com.ferreteria.catalog_service.dto.ApiResponse;
import com.ferreteria.catalog_service.dto.RegionRequestDTO;
import com.ferreteria.catalog_service.dto.RegionResponseDTO;
import com.ferreteria.catalog_service.service.RegionService;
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
@RequestMapping({"/regions/v1", "/regions"})
@RequiredArgsConstructor
@Tag(name = "Regiones", description = "Gestión de regiones")
public class RegionController {

    private final RegionService service;

    @GetMapping
    @Operation(summary = "Listar todas las regiones activas")
    public ResponseEntity<ApiResponse<List<RegionResponseDTO>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAllActive().stream()
                .map(RegionResponseDTO::fromEntity)
                .toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener región por ID")
    public ResponseEntity<ApiResponse<RegionResponseDTO>> findById(@Parameter(description = "ID de la región") @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(RegionResponseDTO.fromEntity(service.findById(id))));
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Verificar si existe una región")
    public ResponseEntity<Boolean> exists(@Parameter(description = "ID de la región") @PathVariable Long id) {
        return ResponseEntity.ok(service.existsById(id));
    }

    @PostMapping
    @Operation(summary = "Crear región (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RegionResponseDTO>> create(@Valid @RequestBody RegionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                RegionResponseDTO.fromEntity(service.create(request.toEntity())), "Región creada"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar región (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RegionResponseDTO>> update(@Parameter(description = "ID de la región") @PathVariable Long id, @Valid @RequestBody RegionRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.ok(
                RegionResponseDTO.fromEntity(service.update(id, request.toEntity())), "Región actualizada"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar región (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@Parameter(description = "ID de la región") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Región eliminada"));
    }
}