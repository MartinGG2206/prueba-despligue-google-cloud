package com.agrotech.api.dto.common;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoteRequest(
        @NotBlank @Size(max = 50) String codigo,
        @NotNull Long cultivoId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal area,
        @NotNull LocalDate fechaCreacion,
        @NotBlank @Size(max = 60) String estado
) {
}
