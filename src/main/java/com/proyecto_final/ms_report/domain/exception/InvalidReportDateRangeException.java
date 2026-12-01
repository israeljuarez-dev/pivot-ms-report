package com.proyecto_final.ms_report.domain.exception;

import java.time.LocalDate;
import lombok.Getter;

/**
 * Se lanza cuando la fecha de inicio del reporte es posterior a la fecha de fin.
 */
@Getter
public class InvalidReportDateRangeException extends RuntimeException {

    private final LocalDate startDate;
    private final LocalDate endDate;

    public InvalidReportDateRangeException(LocalDate startDate, LocalDate endDate) {
        super("startDate " + startDate + " must not be after endDate " + endDate);
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
