package com.proyecto_final.ms_report.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_report.application.port.in.use_cases.FindLastCardMovementsUseCase;
import com.proyecto_final.ms_report.application.port.in.use_cases.FindProductReportUseCase;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response.MovementReportItemResponseDto;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response.ProductReportResponseDto;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.mapper.ReportRestMapper;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final FindProductReportUseCase findProductReportUseCase;
    private final FindLastCardMovementsUseCase findLastCardMovementsUseCase;
    private final ReportRestMapper reportRestMapper;

    @GetMapping("/products")
    public Single<ProductReportResponseDto> findProductReport(
            @RequestParam String productId,
            @RequestParam ProductTypeEnum productType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return findProductReportUseCase
                .findReport(reportRestMapper.toQueryDto(productId, productType, startDate, endDate))
                .map(movements -> reportRestMapper.toProductReportResponse(productId, productType, movements));
    }

    @GetMapping("/cards/{cardId}/last-movements")
    public Flowable<MovementReportItemResponseDto> findLastCardMovements(@PathVariable String cardId) {
        return findLastCardMovementsUseCase.findLastMovements(cardId)
                .map(reportRestMapper::toItemResponse);
    }
}
