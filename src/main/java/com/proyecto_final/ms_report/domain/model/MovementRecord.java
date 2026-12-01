package com.proyecto_final.ms_report.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * Copia de solo lectura de un movimiento, reconstruida a partir de los eventos
 * publicados por ms-transaction. ms-report no accede a la base de datos de
 * ms-transaction: cada microservicio conserva su propia base (database per service).
 */
@Getter
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MovementRecord {

    @EqualsAndHashCode.Include
    private final String id;

    // Identificador del movimiento original en ms-transaction (clave de idempotencia)
    private final String movementId;

    private final String productId;

    private final ProductTypeEnum productType;

    // Solo presente cuando el movimiento proviene de una tarjeta de débito o crédito
    private final String cardId;

    private final MovementTypeEnum movementType;

    private final BigDecimal amount;

    private final BigDecimal balanceAfterMovement;

    private final Instant occurredAt;
}
