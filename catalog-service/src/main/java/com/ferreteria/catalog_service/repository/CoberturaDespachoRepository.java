package com.ferreteria.catalog_service.repository;

import com.ferreteria.catalog_service.model.CoberturaDespacho;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CoberturaDespachoRepository extends JpaRepository<CoberturaDespacho, Long> {
    // La comuna y su región se cargan junto con la cobertura en una sola consulta (JOIN):
    // evita el problema N+1 al listar y que la relación LAZY se lea fuera de la sesión
    // (LazyInitializationException) al armar la respuesta.
    @EntityGraph(attributePaths = {"comuna", "comuna.region"})
    Optional<CoberturaDespacho> findByComunaId(Long comunaId);

    @EntityGraph(attributePaths = {"comuna", "comuna.region"})
    List<CoberturaDespacho> findByIsCoveredTrueAndIsActiveTrue();
    boolean existsByComunaId(Long comunaId);
    void deleteByComunaId(Long comunaId);
}