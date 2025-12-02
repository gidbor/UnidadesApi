
package com.unidadesApi.sic.domain.recorrido.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class RecorridoDomainService {

    // Estados:
    // 0 = Inactivo
    // 1 = Activo
    // 2 = Agendado

    private RecorridoDomainService() {
        // Utility class: no instanciable
    }

    public static BigDecimal calcularEstado(OffsetDateTime fechaInicio,
                                            OffsetDateTime fechaFin,
                                            OffsetDateTime ahora) {

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin del recorrido son obligatorias.");
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha final del recorrido no puede ser anterior a la inicial.");
        }

        if (ahora == null) {
            ahora = OffsetDateTime.now();
        }

        if (ahora.isBefore(fechaInicio)) {
            // Todavía no inicia → Agendado
            return BigDecimal.valueOf(2);
        } else if (!ahora.isAfter(fechaFin)) {
            // Entre inicio y fin (inclusive) → Activo
            return BigDecimal.ONE;
        } else {
            // Después de la fecha final → Inactivo
            return BigDecimal.ZERO;
        }
    }
}
