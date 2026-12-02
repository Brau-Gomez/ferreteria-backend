package com.ferreteria.order_service.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Anexo 1 de la EP3: el vendedor solo visualiza las órdenes (lista y detalle).
 * Cambiar el estado o registrar un pago queda reservado al administrador.
 */
class PermisosVendedorTest {

    private static String reglaDe(String nombre) {
        for (Method m : OrderController.class.getDeclaredMethods()) {
            if (m.getName().equals(nombre)) {
                PreAuthorize regla = m.getAnnotation(PreAuthorize.class);
                assertNotNull(regla, nombre + " debe tener @PreAuthorize");
                return regla.value();
            }
        }
        throw new AssertionError("no se encontró el método " + nombre);
    }

    @Test
    void cambiarElEstadoDeUnaOrdenEsSoloDeAdmin() {
        assertEquals("hasRole('ADMIN')", reglaDe("actualizarEstado"));
    }

    @Test
    void registrarUnPagoEsSoloDeAdmin() {
        assertEquals("hasRole('ADMIN')", reglaDe("registrarPago"));
    }
}
