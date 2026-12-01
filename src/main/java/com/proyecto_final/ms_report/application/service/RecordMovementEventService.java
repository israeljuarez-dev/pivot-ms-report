package com.proyecto_final.ms_report.application.service;

import com.proyecto_final.ms_report.application.port.in.dto.MovementEventDto;
import com.proyecto_final.ms_report.application.port.in.use_cases.RecordMovementEventUseCase;
import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import io.reactivex.rxjava3.core.Completable;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RecordMovementEventService implements RecordMovementEventUseCase {

    private final MovementRecordRepositoryPort movementRecordRepositoryPort;

    @Override
    public Completable record(MovementEventDto movementEventDto) {
        return movementRecordRepositoryPort.existsByMovementId(movementEventDto.movementId())
                .flatMapCompletable(alreadyRecorded -> saveIfNotRecorded(movementEventDto, alreadyRecorded));
    }

    private Completable saveIfNotRecorded(MovementEventDto movementEventDto, boolean alreadyRecorded) {
        if (alreadyRecorded) {
            log.warn("Movement event ignored, {} was already recorded", movementEventDto.movementId());
            return Completable.complete();
        }
        return movementRecordRepositoryPort.save(buildRecord(movementEventDto)).ignoreElement();
    }

    private MovementRecord buildRecord(MovementEventDto movementEventDto) {
        return MovementRecord.builder()
                .id(UUID.randomUUID().toString())
                .movementId(movementEventDto.movementId())
                .productId(movementEventDto.productId())
                .productType(movementEventDto.productType())
                .cardId(movementEventDto.cardId())
                .movementType(movementEventDto.movementType())
                .amount(movementEventDto.amount())
                .balanceAfterMovement(movementEventDto.balanceAfterMovement())
                .occurredAt(movementEventDto.occurredAt())
                .build();
    }
}
