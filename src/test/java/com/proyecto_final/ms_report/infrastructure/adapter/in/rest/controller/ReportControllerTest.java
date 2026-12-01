package com.proyecto_final.ms_report.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_report.application.port.in.use_cases.FindLastCardMovementsUseCase;
import com.proyecto_final.ms_report.application.port.in.use_cases.FindProductReportUseCase;
import com.proyecto_final.ms_report.domain.exception.InvalidReportDateRangeException;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.exception.GlobalExceptionHandler;
import com.proyecto_final.ms_report.infrastructure.adapter.in.rest.mapper.ReportRestMapper;
import com.proyecto_final.ms_report.support.MovementRecordMother;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportController")
class ReportControllerTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private FindProductReportUseCase findProductReportUseCase;

    @Mock
    private FindLastCardMovementsUseCase findLastCardMovementsUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        ReportRestMapper reportRestMapper = new ReportRestMapper();
        ReportController reportController = new ReportController(
                findProductReportUseCase, findLastCardMovementsUseCase, reportRestMapper);
        Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

        webTestClient = WebTestClient.bindToController(reportController)
                .controllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    @Nested
    @DisplayName("GET /reports/products")
    class FindProductReport {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findProductReport - parametros validos - retorna 200 con el reporte")
            void findProductReport_validParameters_returns200WithReport() {
                // Arrange
                MovementRecord record = MovementRecordMother.depositRecord();
                when(findProductReportUseCase.findReport(any())).thenReturn(Single.just(List.of(record)));

                // Act + Assert
                webTestClient.get().uri(uriBuilder -> uriBuilder.path("/reports/products")
                                .queryParam("productId", record.getProductId())
                                .queryParam("productType", ProductTypeEnum.ACCOUNT)
                                .queryParam("startDate", "2026-01-01")
                                .queryParam("endDate", "2026-01-31")
                                .build())
                        .exchange()
                        .expectStatus().isOk();
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("findProductReport - startDate posterior a endDate - retorna 400")
            void findProductReport_startDateAfterEndDate_returns400() {
                // Arrange
                when(findProductReportUseCase.findReport(any()))
                        .thenReturn(Single.error(new InvalidReportDateRangeException(
                                java.time.LocalDate.of(2026, 2, 10), java.time.LocalDate.of(2026, 2, 1))));

                // Act + Assert
                webTestClient.get().uri(uriBuilder -> uriBuilder.path("/reports/products")
                                .queryParam("productId", "account-001")
                                .queryParam("productType", ProductTypeEnum.ACCOUNT)
                                .queryParam("startDate", "2026-02-10")
                                .queryParam("endDate", "2026-02-01")
                                .build())
                        .exchange()
                        .expectStatus().isBadRequest();
            }

            @Test
            @DisplayName("findProductReport - falta el parametro productId - retorna 400")
            void findProductReport_missingProductIdParameter_returns400() {
                // Act + Assert
                webTestClient.get().uri(uriBuilder -> uriBuilder.path("/reports/products")
                                .queryParam("productType", ProductTypeEnum.ACCOUNT)
                                .queryParam("startDate", "2026-01-01")
                                .queryParam("endDate", "2026-01-31")
                                .build())
                        .exchange()
                        .expectStatus().isBadRequest();
            }
        }
    }

    @Nested
    @DisplayName("GET /reports/cards/{cardId}/last-movements")
    class FindLastCardMovements {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findLastCardMovements - tarjeta con movimientos - retorna 200 con la lista")
            void findLastCardMovements_cardWithMovements_returns200WithList() {
                // Arrange
                MovementRecord record = MovementRecordMother.cardConsumptionRecord();
                when(findLastCardMovementsUseCase.findLastMovements(record.getCardId()))
                        .thenReturn(Flowable.just(record));

                // Act + Assert
                webTestClient.get().uri("/reports/cards/{cardId}/last-movements", record.getCardId())
                        .exchange()
                        .expectStatus().isOk();
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("findLastCardMovements - tarjeta sin movimientos - retorna 200 con lista vacia")
            void findLastCardMovements_cardWithNoMovements_returns200WithEmptyList() {
                // Arrange
                when(findLastCardMovementsUseCase.findLastMovements("no-movements-card"))
                        .thenReturn(Flowable.empty());

                // Act + Assert
                webTestClient.get().uri("/reports/cards/{cardId}/last-movements", "no-movements-card")
                        .exchange()
                        .expectStatus().isOk()
                        .expectBodyList(Object.class)
                        .hasSize(0);
            }
        }
    }
}