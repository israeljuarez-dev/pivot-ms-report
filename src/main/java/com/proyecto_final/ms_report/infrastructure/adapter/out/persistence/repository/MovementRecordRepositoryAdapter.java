package com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.mapper.MovementRecordPersistenceMapper;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MovementRecordRepositoryAdapter implements MovementRecordRepositoryPort {

    private final MovementRecordRepository movementRecordRepository;
    private final MovementRecordPersistenceMapper movementRecordPersistenceMapper;

    @Override
    public Single<MovementRecord> save(MovementRecord movementRecord) {
        return movementRecordRepository.save(movementRecordPersistenceMapper.toEntity(movementRecord))
                .map(movementRecordPersistenceMapper::toDomain);
    }

    @Override
    public Single<Boolean> existsByMovementId(String movementId) {
        return movementRecordRepository.existsByMovementId(movementId);
    }

    @Override
    public Flowable<MovementRecord> findByProductIdAndProductTypeAndOccurredAtBetween(
            String productId, ProductTypeEnum productType, Instant start, Instant end) {
        return movementRecordRepository
                .findByProductIdAndProductTypeAndOccurredAtBetween(productId, productType, start, end)
                .map(movementRecordPersistenceMapper::toDomain);
    }

    @Override
    public Flowable<MovementRecord> findTop10ByCardIdOrderByOccurredAtDesc(String cardId) {
        return movementRecordRepository.findTop10ByCardIdOrderByOccurredAtDesc(cardId)
                .map(movementRecordPersistenceMapper::toDomain);
    }
}