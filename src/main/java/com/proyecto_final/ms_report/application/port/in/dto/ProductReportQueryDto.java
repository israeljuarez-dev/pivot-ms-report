package com.proyecto_final.ms_report.application.port.in.dto;

import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record ProductReportQueryDto(
        String productId,
        ProductTypeEnum productType,
        LocalDate startDate,
        LocalDate endDate) {
}
