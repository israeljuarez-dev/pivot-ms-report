package com.proyecto_final.ms_report.infrastructure.adapter.out.persistence.entity;

import com.proyecto_final.ms_report.domain.model.MovementTypeEnum;
import com.proyecto_final.ms_report.domain.model.ProductTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document(collection = "movement_read_models")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MovementRecordEntity {

    @Id
    @EqualsAndHashCode.Include
    private String id;

    private String movementId;

    private String productId;

    private ProductTypeEnum productType;

    private String cardId;

    private MovementTypeEnum movementType;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal amount;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal balanceAfterMovement;

    private Instant occurredAt;
}
