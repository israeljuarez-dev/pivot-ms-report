package com.proyecto_final.ms_report.application.service;

import com.proyecto_final.ms_report.application.port.in.use_cases.FindLastCardMovementsUseCase;
import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import io.reactivex.rxjava3.core.Flowable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindLastCardMovementsService implements FindLastCardMovementsUseCase {

    private final MovementRecordRepositoryPort movementRecordRepositoryPort;

    @Override
    public Flowable<MovementRecord> findLastMovements(String cardId) {
        return movementRecordRepositoryPort.findTop10ByCardIdOrderByOccurredAtDesc(cardId);
    }
}
