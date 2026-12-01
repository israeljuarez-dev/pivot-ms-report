package com.proyecto_final.ms_report.application.port.out;

import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.time.Instant;

public interface MovementRecordRepositoryPort {

    Single<MovementRecord> save(MovementRecord movementRecord);

    Single<Boolean> existsByMovementId(String movementId);

    Flowable<MovementRecord> findByProductIdAndProductTypeAndOccurredAtBetween(
            String productId, ProductTypeEnum productType, Instant start, Instant end);

    Flowable<MovementRecord> findTop10ByCardIdOrderByOccurredAtDesc(String cardId);
}