package com.proyecto_final.ms_report.application.port.in.use_cases;

import com.proyecto_final.ms_report.application.port.in.dto.ProductReportQueryDto;
import com.proyecto_final.ms_report.domain.model.MovementRecord;
import io.reactivex.rxjava3.core.Single;
import java.util.List;

/**
 * Caso de uso: reporte general de movimientos de un producto en un intervalo de fechas.
 */
public interface FindProductReportUseCase {

    /**
     * Obtiene los movimientos del producto dentro del intervalo indicado.
     *
     * @param productReportQueryDto producto, tipo e intervalo de fechas
     * @return movimientos encontrados (vacío si no hubo ninguno en el intervalo)
     */
    Single<List<MovementRecord>> findReport(ProductReportQueryDto productReportQueryDto);
}
