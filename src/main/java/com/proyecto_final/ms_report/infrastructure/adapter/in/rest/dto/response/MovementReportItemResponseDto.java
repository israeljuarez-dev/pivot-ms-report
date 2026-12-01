package com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response;

import com.proyecto_final.ms_report.domain.model.MovementTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;

@Builder
public record MovementReportItemResponseDto(
        String movementId,
        String productId,
        MovementTypeEnum movementType,
        BigDecimal amount,
        BigDecimal balanceAfterMovement,
        Instant occurredAt) {
}
