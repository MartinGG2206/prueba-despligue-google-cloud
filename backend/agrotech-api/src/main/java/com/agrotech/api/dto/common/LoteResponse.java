package com.agrotech.api.dto.common;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoteResponse(
        Long id,
        String codigo,
        Long cultivoId,
        String cultivoNombre,
        String fincaNombre,
        BigDecimal area,
        LocalDate fechaCreacion,
        String estado
) {
}
