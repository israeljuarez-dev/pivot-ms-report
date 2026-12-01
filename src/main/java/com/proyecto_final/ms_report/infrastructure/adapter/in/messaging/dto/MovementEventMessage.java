package com.proyecto_final.ms_report.infrastructure.adapter.in.messaging.dto;

import com.proyecto_final.ms_report.domain.model.MovementTypeEnum;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Forma del mensaje JSON publicado por ms-transaction en el tópico de movimientos.
 * Debe coincidir exactamente con el evento que publica KafkaMovementEventPublisher
 * en ms-transaction (ver sección de adiciones a ms-transaction).
 */
public record MovementEventMessage(
        String movementId,
        String productId,
        ProductTypeEnum productType,
        String cardId,
        MovementTypeEnum movementType,
        BigDecimal amount,
        BigDecimal balanceAfterMovement,
        Instant occurredAt) {
}
