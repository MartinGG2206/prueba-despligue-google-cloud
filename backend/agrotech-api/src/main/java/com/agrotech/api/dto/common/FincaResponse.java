package com.agrotech.api.dto.common;

public record FincaResponse(
        Long id,
        String nombre,
        String ubicacion,
        String propietario
) {
}
