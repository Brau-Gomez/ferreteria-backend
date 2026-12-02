package com.ferreteria.catalog_service.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestBody;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Los controllers del catálogo no deben recibir ni devolver entidades JPA:
 * la API trabaja con DTO para no exponer campos internos (auditoría, versión)
 * ni permitir asignación masiva desde el JSON de entrada.
 */
class ContratoSinEntidadesTest {

    private static final String PAQUETE_MODELO = "com.ferreteria.catalog_service.model.";

    private static List<String> usosDeEntidades(Class<?> controller) {
        List<String> encontrados = new ArrayList<>();
        for (Method m : controller.getDeclaredMethods()) {
            if (!java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                continue;
            }
            if (m.getGenericReturnType().getTypeName().contains(PAQUETE_MODELO)) {
                encontrados.add(m.getName() + " devuelve una entidad");
            }
            for (Parameter p : m.getParameters()) {
                if (p.isAnnotationPresent(RequestBody.class)
                        && p.getParameterizedType().getTypeName().contains(PAQUETE_MODELO)) {
                    encontrados.add(m.getName() + " recibe una entidad");
                }
            }
        }
        return encontrados;
    }

    @Test
    void regionesTrabajaConDto() {
        assertEquals(List.of(), usosDeEntidades(RegionController.class));
    }

    @Test
    void comunasTrabajaConDto() {
        assertEquals(List.of(), usosDeEntidades(ComunaController.class));
    }

    @Test
    void coberturaTrabajaConDto() {
        assertEquals(List.of(), usosDeEntidades(CoberturaDespachoController.class));
    }
}
