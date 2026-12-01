package com.proyecto_final.ms_report.application.service;

import com.proyecto_final.ms_report.application.port.in.dto.MovementEventDto;
import com.proyecto_final.ms_report.application.port.out.MovementRecordRepositoryPort;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import com.proyecto_final.ms_report.support.MovementRecordMother;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecordMovementEventService")
class RecordMovementEventServiceTest {

    @Mock
    private MovementRecordRepositoryPort movementRecordRepositoryPort;

    @Captor
    private ArgumentCaptor<MovementRecord> recordCaptor;

    @InjectMocks
    private RecordMovementEventService recordMovementEventService;

    @Nested
    @DisplayName("record")
    class Record {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("record - evento nuevo no registrado - lo guarda y completa")
            void record_newUnrecordedEvent_savesItAndCompletes() {
                // Arrange
                MovementEventDto dto = MovementRecordMother.depositEventDto();
                when(movementRecordRepositoryPort.existsByMovementId(dto.movementId()))
                        .thenReturn(Single.just(false));
                when(movementRecordRepositoryPort.save(any(MovementRecord.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<Void> testObserver = recordMovementEventService.record(dto).test();

                // Assert
                testObserver.assertComplete();
                testObserver.assertNoErrors();
                verify(movementRecordRepositoryPort).save(recordCaptor.capture());
                MovementRecord saved = recordCaptor.getValue();
                assertAll(
                        () -> assertEquals(dto.movementId(), saved.getMovementId()),
                        () -> assertEquals(dto.productId(), saved.getProductId()),
                        () -> assertEquals(dto.amount(), saved.getAmount())
                );
            }
        }

        @Nested
        @Tag("rare-case")
        @DisplayName("Casos poco frecuentes")
        class RareCases {

            @Test
            @DisplayName("record - el evento ya fue registrado (reentrega de Kafka) - no guarda de nuevo")
            void record_alreadyRecordedEvent_doesNotSaveAgain() {
                // Arrange
                MovementEventDto dto = MovementRecordMother.depositEventDto();
                when(movementRecordRepositoryPort.existsByMovementId(dto.movementId()))
                        .thenReturn(Single.just(true));

                // Act
                TestObserver<Void> testObserver = recordMovementEventService.record(dto).test();

                // Assert
                testObserver.assertComplete();
                testObserver.assertNoErrors();
                verify(movementRecordRepositoryPort, never()).save(any());
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("record - la verificacion de duplicado falla con error no declarado - propaga el error")
            void record_existsCheckFailsWithUnexpectedError_propagatesError() {
                // Arrange
                MovementEventDto dto = MovementRecordMother.depositEventDto();
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(movementRecordRepositoryPort.existsByMovementId(dto.movementId()))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<Void> testObserver = recordMovementEventService.record(dto).test();

                // Assert
                testObserver.assertError(databaseError);
                verify(movementRecordRepositoryPort, never()).save(any());
            }
        }
    }
}