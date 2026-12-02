package com.ferreteria.order_service.controller;

import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentSimulatorController {

    @PostMapping("/simular")
    public ResponseEntity<Map<String, Object>> simular(@Valid @RequestBody PaymentRequest request) {
        String numero = request.getNumeroTarjeta() == null
                ? ""
                : request.getNumeroTarjeta().replaceAll("\\D", "");

        // Regla de la simulación (la misma que anuncia el checkout): una tarjeta
        // terminada en 0000 es rechazada por el banco.
        boolean aprobado = numero.length() >= 12 && !numero.endsWith("0000");
        return ResponseEntity.ok(Map.of(
                "aprobado", aprobado,
                "estado", aprobado ? "APROBADO" : "RECHAZADO",
                "mensaje", aprobado ? "Pago aprobado." : "El banco rechazó la tarjeta.",
                "monto", request.getMonto() == null ? BigDecimal.ZERO : request.getMonto(),
                "moneda", request.getMoneda() == null ? "CLP" : request.getMoneda()
        ));
    }

    @Data
    public static class PaymentRequest {
        @NotBlank(message = "El número de tarjeta es obligatorio")
        @Pattern(regexp = "^[0-9 ]{12,23}$", message = "El número de tarjeta debe tener entre 12 y 19 dígitos")
        private String numeroTarjeta;

        @NotNull(message = "El monto es obligatorio")
        @PositiveOrZero(message = "El monto no puede ser negativo")
        private BigDecimal monto;

        @Size(max = 3, message = "La moneda debe ser un código de 3 letras, como CLP")
        private String moneda;
    }
}
