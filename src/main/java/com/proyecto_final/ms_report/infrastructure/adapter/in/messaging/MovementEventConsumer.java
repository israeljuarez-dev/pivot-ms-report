package com.proyecto_final.ms_report.infrastructure.adapter.in.messaging;

import com.proyecto_final.ms_report.application.port.in.dto.MovementEventDto;
import com.proyecto_final.ms_report.application.port.in.use_cases.RecordMovementEventUseCase;
import com.proyecto_final.ms_report.domain.exception.InvalidMovementEventException;
import com.proyecto_final.ms_report.infrastructure.adapter.in.messaging.dto.MovementEventMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Adaptador de entrada: consume los eventos de movimiento publicados por ms-transaction
 * y los registra en el modelo de lectura de ms-report.
 * El contenedor de Kafka usa hilos propios (no los del request reactivo de WebFlux),
 * por lo que aquí se bloquea deliberadamente con blockingAwait() para esperar el
 * resultado antes de confirmar el offset.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MovementEventConsumer {

    private final RecordMovementEventUseCase recordMovementEventUseCase;

    @KafkaListener(topics = "${report.kafka.movement-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMovementEvent(final MovementEventMessage message) {
        validate(message);
        log.info("Procesando evento de movimiento [movementId={}]", message.movementId());
        recordMovementEventUseCase.record(toDto(message)).blockingAwait();
    }

    private void validate(final MovementEventMessage message) {
        if (message.amount() == null || message.amount().signum() <= 0) {
            log.warn("Evento de movimiento inválido: monto no positivo [movementId={}]", message.movementId());
            throw new InvalidMovementEventException("amount must be positive");
        }
        if (message.movementId() == null || message.movementId().isBlank()) {
            log.warn("Evento de movimiento inválido: referencia vacía");
            throw new InvalidMovementEventException("movementId must not be blank");
        }
    }

    private MovementEventDto toDto(MovementEventMessage message) {
        return MovementEventDto.builder()
                .movementId(message.movementId())
                .productId(message.productId())
                .productType(message.productType())
                .cardId(message.cardId())
                .movementType(message.movementType())
                .amount(message.amount())
                .balanceAfterMovement(message.balanceAfterMovement())
                .occurredAt(message.occurredAt())
                .build();
    }
}
