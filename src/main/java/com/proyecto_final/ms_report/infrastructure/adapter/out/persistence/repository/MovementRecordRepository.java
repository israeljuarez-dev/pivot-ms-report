package com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.entity.MovementRecordEntity;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.time.Instant;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface MovementRecordRepository extends RxJava3CrudRepository<MovementRecordEntity, String> {

    Single<Boolean> existsByMovementId(String movementId);

    Flowable<MovementRecordEntity> findByProductIdAndProductTypeAndOccurredAtBetween(
            String productId, ProductTypeEnum productType, Instant start, Instant end);

    Flowable<MovementRecordEntity> findTop10ByCardIdOrderByOccurredAtDesc(String cardId);
}
