package com.agrotech.api.dto.common;

import java.time.LocalDate;

public record CultivoResponse(
        Long id,
        String nombre,
        String tipo,
        LocalDate fechaSiembra,
        String estado,
        Long fincaId,
        String fincaNombre
) {
}
