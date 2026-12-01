package com.proyecto_final.ms_report.application.port.in.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.proyecto_final.ms_report.domain.model.MovementTypeEnum;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import lombok.Builder;

/**
 * Datos de entrada del caso de uso que registra un evento de movimiento consumido de Kafka.
 */
@Builder
public record MovementEventDto(
        String movementId,
        String productId,
        ProductTypeEnum productType,
        String cardId,
        MovementTypeEnum movementType,
        BigDecimal amount,
        BigDecimal balanceAfterMovement,
        Instant occurredAt) {
}