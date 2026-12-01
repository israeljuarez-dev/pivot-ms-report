package com.proyecto_final.ms_report.application.service;

import com.proyecto_final.ms_report.application.port.in.dto.ProductReportQueryDto;
import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.application.validator.ReportDateRangeValidator;
import com.proyecto_final.ms_report.domain.exception.InvalidReportDateRangeException;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import com.proyecto_final.ms_report.support.MovementRecordMother;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.observers.TestObserver;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ReportDateRangeValidator es un colaborador simple y puro: se usa una instancia real, no un mock.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FindProductReportService")
class FindProductReportServiceTest {

    @Mock
    private MovementRecordRepositoryPort movementRecordRepositoryPort;

    private FindProductReportService findProductReportService;

    @BeforeEach
    void setUp() {
        findProductReportService = new FindProductReportService(
                movementRecordRepositoryPort, new ReportDateRangeValidator());
    }

    @Nested
    @DisplayName("findReport")
    class FindReport {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findReport - intervalo valido con movimientos - retorna la lista de movimientos")
            void findReport_validRangeWithMovements_returnsMovementsList() {
                // Arrange
                MovementRecord record = MovementRecordMother.depositRecord();
                ProductReportQueryDto query = ProductReportQueryDto.builder()
                        .productId(record.getProductId())
                        .productType(ProductTypeEnum.ACCOUNT)
                        .startDate(LocalDate.of(2026, 1, 1))
                        .endDate(LocalDate.of(2026, 1, 31))
                        .build();
                when(movementRecordRepositoryPort.findByProductIdAndProductTypeAndOccurredAtBetween(
                        eq(query.productId()), eq(query.productType()), any(), any()))
                        .thenReturn(Flowable.just(record));

                // Act
                TestObserver<List<MovementRecord>> testObserver = findProductReportService.findReport(query).test();

                // Assert
                testObserver.assertComplete();
                List<MovementRecord> result = testObserver.values().get(0);
                assertNotNull(result);
                assertEquals(1, result.size());
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("findReport - intervalo valido sin movimientos - retorna lista vacia sin error")
            void findReport_validRangeWithNoMovements_returnsEmptyListWithoutError() {
                // Arrange
                ProductReportQueryDto query = ProductReportQueryDto.builder()
                        .productId(MovementRecordMother.VALID_PRODUCT_ID)
                        .productType(ProductTypeEnum.ACCOUNT)
                        .startDate(LocalDate.of(2026, 1, 1))
                        .endDate(LocalDate.of(2026, 1, 1))
                        .build();
                when(movementRecordRepositoryPort.findByProductIdAndProductTypeAndOccurredAtBetween(
                        eq(query.productId()), eq(query.productType()), any(), any()))
                        .thenReturn(Flowable.empty());

                // Act
                TestObserver<List<MovementRecord>> testObserver = findProductReportService.findReport(query).test();

                // Assert
                testObserver.assertComplete();
                assertEquals(0, testObserver.values().get(0).size());
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("findReport - startDate posterior a endDate - lanza InvalidReportDateRangeException "
                    + "sin consultar el repositorio")
            void findReport_startDateAfterEndDate_throwsInvalidRangeWithoutQueryingRepository() {
                // Arrange
                ProductReportQueryDto query = ProductReportQueryDto.builder()
                        .productId(MovementRecordMother.VALID_PRODUCT_ID)
                        .productType(ProductTypeEnum.ACCOUNT)
                        .startDate(LocalDate.of(2026, 2, 10))
                        .endDate(LocalDate.of(2026, 2, 1))
                        .build();

                // Act
                TestObserver<List<MovementRecord>> testObserver = findProductReportService.findReport(query).test();

                // Assert
                testObserver.assertError(InvalidReportDateRangeException.class);
                verify(movementRecordRepositoryPort, never())
                        .findByProductIdAndProductTypeAndOccurredAtBetween(any(), any(), any(), any());
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("findReport - el repositorio falla con error no declarado - propaga el error")
            void findReport_repositoryFailsWithUnexpectedError_propagatesError() {
                // Arrange
                ProductReportQueryDto query = ProductReportQueryDto.builder()
                        .productId(MovementRecordMother.VALID_PRODUCT_ID)
                        .productType(ProductTypeEnum.ACCOUNT)
                        .startDate(LocalDate.of(2026, 1, 1))
                        .endDate(LocalDate.of(2026, 1, 31))
                        .build();
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(movementRecordRepositoryPort.findByProductIdAndProductTypeAndOccurredAtBetween(
                        eq(query.productId()), eq(query.productType()), any(), any()))
                        .thenReturn(Flowable.error(databaseError));

                // Act
                TestObserver<List<MovementRecord>> testObserver = findProductReportService.findReport(query).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
