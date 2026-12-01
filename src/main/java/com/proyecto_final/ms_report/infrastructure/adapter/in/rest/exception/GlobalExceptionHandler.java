package com.proyecto_final.ms_report.infrastructure.adapter.in.rest.exception;

import com.proyecto_final.ms_report.domain.exception.InvalidReportDateRangeException;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.dto.response.ErrorResponseDto;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final Clock clock;

    @ExceptionHandler(InvalidReportDateRangeException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidDateRange(InvalidReportDateRangeException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), List.of());
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponseDto> handleUnreadableRequest(ServerWebInputException exception) {
        log.warn("Invalid request parameters: {}", exception.getReason());
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid request parameters", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleUnexpected(Exception exception) {
        log.error("Unexpected error", exception);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", List.of());
    }

    private ResponseEntity<ErrorResponseDto> buildResponse(HttpStatus status, String message, List<String> details) {
        ErrorResponseDto body = new ErrorResponseDto(
                Instant.now(clock), status.value(), status.getReasonPhrase(), message, details);
        return ResponseEntity.status(status).body(body);
    }
}
