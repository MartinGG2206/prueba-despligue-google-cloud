package com.agrotech.api.dto.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FincaRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 180) String ubicacion,
        @NotBlank @Size(max = 120) String propietario
) {
}
