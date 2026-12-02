package com.ferreteria.product_service.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Anexo 1 de la EP3: el vendedor solo visualiza productos (lista y detalle).
 * Ningún endpoint que modifica datos puede aceptar el rol VENDEDOR.
 */
class PermisosVendedorTest {

    private static boolean esEscritura(Method m) {
        return m.isAnnotationPresent(PostMapping.class)
                || m.isAnnotationPresent(PutMapping.class)
                || m.isAnnotationPresent(PatchMapping.class)
                || m.isAnnotationPresent(DeleteMapping.class);
    }

    private static List<String> escriturasQuePermitenVendedor(Class<?> controller) {
        List<String> encontradas = new ArrayList<>();
        for (Method m : controller.getDeclaredMethods()) {
            PreAuthorize regla = m.getAnnotation(PreAuthorize.class);
            if (esEscritura(m) && regla != null && regla.value().contains("VENDEDOR")) {
                encontradas.add(m.getName());
            }
        }
        return encontradas;
    }

    @Test
    void elVendedorNoPuedeModificarProductos() {
        assertEquals(List.of(), escriturasQuePermitenVendedor(ProductController.class));
    }

    @Test
    void elVendedorNoPuedeModificarCategorias() {
        assertEquals(List.of(), escriturasQuePermitenVendedor(CategoryController.class));
    }

    @Test
    void crearEditarYEliminarProductoSonSoloDeAdmin() throws Exception {
        for (String nombre : List.of("crear", "actualizar", "eliminar")) {
            Method m = null;
            for (Method candidato : ProductController.class.getDeclaredMethods()) {
                if (candidato.getName().equals(nombre) && esEscritura(candidato)) {
                    m = candidato;
                }
            }
            assertNotNull(m, "no se encontró el método " + nombre);
            PreAuthorize regla = m.getAnnotation(PreAuthorize.class);
            assertNotNull(regla, nombre + " debe tener @PreAuthorize");
            assertEquals("hasRole('ADMIN')", regla.value(), nombre);
        }
    }

    @Test
    void elVendedorSiPuedeConsultarElStockBajo() throws Exception {
        Method m = ProductController.class.getDeclaredMethod("listarStockBajo");
        assertTrue(m.isAnnotationPresent(GetMapping.class));
        PreAuthorize regla = m.getAnnotation(PreAuthorize.class);
        assertNotNull(regla);
        assertTrue(regla.value().contains("VENDEDOR"));
        assertFalse(esEscritura(m));
    }
}
