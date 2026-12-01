package com.proyecto_final.ms_report.application.service;

import com.proyecto_final.ms_report.application.port.in.dto.ProductReportQueryDto;
import com.proyecto_final.ms_report.application.port.in.use_cases.FindProductReportUseCase;
import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.application.validator.ReportDateRangeValidator;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import io.reactivex.rxjava3.core.Single;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindProductReportService implements FindProductReportUseCase {

    private final MovementRecordRepositoryPort movementRecordRepositoryPort;
    private final ReportDateRangeValidator reportDateRangeValidator;

    @Override
    public Single<List<MovementRecord>> findReport(ProductReportQueryDto productReportQueryDto) {
        return Single.fromCallable(() -> validate(productReportQueryDto))
                .flatMap(validQuery -> movementRecordRepositoryPort
                        .findByProductIdAndProductTypeAndOccurredAtBetween(
                                validQuery.productId(),
                                validQuery.productType(),
                                validQuery.startDate().atStartOfDay().toInstant(ZoneOffset.UTC),
                                validQuery.endDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC))
                        .toList());
    }

    private ProductReportQueryDto validate(ProductReportQueryDto productReportQueryDto) {
        reportDateRangeValidator.validate(productReportQueryDto.startDate(), productReportQueryDto.endDate());
        return productReportQueryDto;
    }
}
