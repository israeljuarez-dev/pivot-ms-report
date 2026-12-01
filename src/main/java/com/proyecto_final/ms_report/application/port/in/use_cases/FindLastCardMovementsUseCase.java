package com.proyecto_final.ms_report.application.port.in.use_cases;

import com.proyecto_final.ms_report.domain.model.MovementRecord;
import io.reactivex.rxjava3.core.Flowable;

/**
 * Caso de uso: últimos 10 movimientos de una tarjeta de débito o crédito.
 */
public interface FindLastCardMovementsUseCase {

    /**
     * Obtiene hasta los 10 movimientos más recientes de la tarjeta indicada.
     *
     * @param cardId identificador de la tarjeta
     * @return flujo con hasta 10 movimientos, ordenados del más reciente al más antiguo
     */
    Flowable<MovementRecord> findLastMovements(String cardId);
}
