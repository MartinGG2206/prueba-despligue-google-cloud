package com.agrotech.api.dto.common;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CultivoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 120) String tipo,
        @NotNull LocalDate fechaSiembra,
        @NotBlank @Size(max = 60) String estado,
        @NotNull Long fincaId
) {
}
