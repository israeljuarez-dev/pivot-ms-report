package com.proyecto_final.ms_report.application.service;

import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.support.MovementRecordMother;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.subscribers.TestSubscriber;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FindLastCardMovementsService")
class FindLastCardMovementsServiceTest {

    @Mock
    private MovementRecordRepositoryPort movementRecordRepositoryPort;

    @InjectMocks
    private FindLastCardMovementsService findLastCardMovementsService;

    @Nested
    @DisplayName("findLastMovements")
    class FindLastMovements {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("findLastMovements - tarjeta con movimientos - retorna el flujo de movimientos")
            void findLastMovements_cardWithMovements_returnsFlowOfMovements() {
                // Arrange
                MovementRecord record = MovementRecordMother.cardConsumptionRecord();
                when(movementRecordRepositoryPort.findTop10ByCardIdOrderByOccurredAtDesc(record.getCardId()))
                        .thenReturn(Flowable.just(record));

                // Act
                TestSubscriber<MovementRecord> testSubscriber =
                        findLastCardMovementsService.findLastMovements(record.getCardId()).test();

                // Assert
                testSubscriber.assertComplete();
                testSubscriber.assertValueCount(1);
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("findLastMovements - tarjeta sin movimientos - retorna un flujo vacio sin error")
            void findLastMovements_cardWithNoMovements_returnsEmptyFlowWithoutError() {
                // Arrange
                when(movementRecordRepositoryPort.findTop10ByCardIdOrderByOccurredAtDesc(
                        MovementRecordMother.VALID_CARD_ID))
                        .thenReturn(Flowable.empty());

                // Act
                TestSubscriber<MovementRecord> testSubscriber = findLastCardMovementsService
                        .findLastMovements(MovementRecordMother.VALID_CARD_ID)
                        .test();

                // Assert
                testSubscriber.assertComplete();
                testSubscriber.assertNoErrors();
                testSubscriber.assertValueCount(0);
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("findLastMovements - el repositorio falla con error no declarado - propaga el error")
            void findLastMovements_repositoryFailsWithUnexpectedError_propagatesError() {
                // Arrange
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(movementRecordRepositoryPort.findTop10ByCardIdOrderByOccurredAtDesc(
                        MovementRecordMother.VALID_CARD_ID))
                        .thenReturn(Flowable.error(databaseError));

                // Act
                TestSubscriber<MovementRecord> testSubscriber = findLastCardMovementsService
                        .findLastMovements(MovementRecordMother.VALID_CARD_ID)
                        .test();

                // Assert
                testSubscriber.assertError(databaseError);
            }
        }
    }
}
