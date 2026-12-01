package com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response;

import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

@Builder
public record ProductReportResponseDto(
        String productId,
        ProductTypeEnum productType,
        int totalMovements,
        BigDecimal totalAmount,
        List<MovementReportItemResponseDto> movements) {
}
