package com.proyecto_final.ms_report.application.port.in.use_cases;

import com.proyecto_final.ms_report.application.port.in.dto.MovementEventDto;
import io.reactivex.rxjava3.core.Completable;

/**
 * Caso de uso: registrar en el modelo de lectura un evento de movimiento consumido de Kafka.
 */
public interface RecordMovementEventUseCase {

    /**
     * Registra el evento de forma idempotente: si ya existe un registro con el mismo
     * movementId, no hace nada.
     *
     * @param movementEventDto evento de movimiento
     * @return completa siempre que el registro termine (nuevo o ya existente)
     */
    Completable record(MovementEventDto movementEventDto);
}