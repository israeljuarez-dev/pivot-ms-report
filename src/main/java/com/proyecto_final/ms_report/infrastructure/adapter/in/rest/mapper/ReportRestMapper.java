package com.proyecto_final.ms_report.infrastructure.adapter.in.rest.mapper;

import com.proyecto_final.ms_report.application.port.in.dto.ProductReportQueryDto;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response.MovementReportItemResponseDto;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response.ProductReportResponseDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ReportRestMapper {

    public ProductReportQueryDto toQueryDto(
            String productId, ProductTypeEnum productType, LocalDate startDate, LocalDate endDate) {
        return ProductReportQueryDto.builder()
                .productId(productId)
                .productType(productType)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }

    public ProductReportResponseDto toProductReportResponse(
            String productId, ProductTypeEnum productType, List<MovementRecord> movements) {
        BigDecimal totalAmount = movements.stream()
                .map(MovementRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ProductReportResponseDto.builder()
                .productId(productId)
                .productType(productType)
                .totalMovements(movements.size())
                .totalAmount(totalAmount)
                .movements(movements.stream().map(this::toItemResponse).toList())
                .build();
    }

    public MovementReportItemResponseDto toItemResponse(MovementRecord movementRecord) {
        return MovementReportItemResponseDto.builder()
                .movementId(movementRecord.getMovementId())
                .productId(movementRecord.getProductId())
                .movementType(movementRecord.getMovementType())
                .amount(movementRecord.getAmount())
                .balanceAfterMovement(movementRecord.getBalanceAfterMovement())
                .occurredAt(movementRecord.getOccurredAt())
                .build();
    }
}
