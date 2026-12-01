package com.proyecto_final.ms_report.support;

import com.proyecto_final.ms_report.application.port.in.dto.MovementEventDto;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.domain.model.MovementTypeEnum;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;

public final class MovementRecordMother {

    public static final String VALID_MOVEMENT_ID = "movement-001";
    public static final String VALID_PRODUCT_ID = "account-001";
    public static final String VALID_CARD_ID = "card-001";
    public static final Instant FIXED_INSTANT = Instant.parse("2026-01-15T10:00:00Z");

    private MovementRecordMother() {
    }

    public static MovementRecord depositRecord() {
        return MovementRecord.builder()
                .id("record-001")
                .movementId(VALID_MOVEMENT_ID)
                .productId(VALID_PRODUCT_ID)
                .productType(ProductTypeEnum.ACCOUNT)
                .cardId(null)
                .movementType(MovementTypeEnum.DEPOSIT)
                .amount(new BigDecimal("500.00"))
                .balanceAfterMovement(new BigDecimal("1500.00"))
                .occurredAt(FIXED_INSTANT)
                .build();
    }

    public static MovementRecord cardConsumptionRecord() {
        return MovementRecord.builder()
                .id("record-002")
                .movementId("movement-002")
                .productId("credit-card-001")
                .productType(ProductTypeEnum.CREDIT_CARD)
                .cardId(VALID_CARD_ID)
                .movementType(MovementTypeEnum.CONSUMPTION)
                .amount(new BigDecimal("150.00"))
                .balanceAfterMovement(new BigDecimal("850.00"))
                .occurredAt(FIXED_INSTANT)
                .build();
    }

    public static MovementEventDto depositEventDto() {
        return MovementEventDto.builder()
                .movementId(VALID_MOVEMENT_ID)
                .productId(VALID_PRODUCT_ID)
                .productType(ProductTypeEnum.ACCOUNT)
                .cardId(null)
                .movementType(MovementTypeEnum.DEPOSIT)
                .amount(new BigDecimal("500.00"))
                .balanceAfterMovement(new BigDecimal("1500.00"))
                .occurredAt(FIXED_INSTANT)
                .build();
    }
}
