package com.proyecto_final.ms_report.application.validator;

import com.proyecto_final.ms_report.domain.exception.InvalidReportDateRangeException;
import java.time.LocalDate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ReportDateRangeValidator {

    public void validate(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            log.warn("Report rejected, startDate {} is after endDate {}", startDate, endDate);
            throw new InvalidReportDateRangeException(startDate, endDate);
        }
    }
}