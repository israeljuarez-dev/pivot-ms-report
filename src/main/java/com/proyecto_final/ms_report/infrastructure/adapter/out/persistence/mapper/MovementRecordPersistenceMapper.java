package com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.mapper;

import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.entity.MovementRecordEntity;
import org.springframework.stereotype.Component;

@Component
public class MovementRecordPersistenceMapper {

    public MovementRecordEntity toEntity(MovementRecord movementRecord) {
        return MovementRecordEntity.builder()
                .id(movementRecord.getId())
                .movementId(movementRecord.getMovementId())
                .productId(movementRecord.getProductId())
                .productType(movementRecord.getProductType())
                .cardId(movementRecord.getCardId())
                .movementType(movementRecord.getMovementType())
                .amount(movementRecord.getAmount())
                .balanceAfterMovement(movementRecord.getBalanceAfterMovement())
                .occurredAt(movementRecord.getOccurredAt())
                .build();
    }

    public MovementRecord toDomain(MovementRecordEntity entity) {
        return MovementRecord.builder()
                .id(entity.getId())
                .movementId(entity.getMovementId())
                .productId(entity.getProductId())
                .productType(entity.getProductType())
                .cardId(entity.getCardId())
                .movementType(entity.getMovementType())
                .amount(entity.getAmount())
                .balanceAfterMovement(entity.getBalanceAfterMovement())
                .occurredAt(entity.getOccurredAt())
                .build();
    }
}
