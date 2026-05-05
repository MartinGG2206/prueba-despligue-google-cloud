package com.agrotech.api.dto.common;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EventoTrazabilidadRequest(
        @NotNull Long loteId,
        @NotBlank @Size(max = 100) String tipoEvento,
        @NotBlank @Size(max = 400) String descripcion,
        @NotBlank @Size(max = 120) String responsable,
        LocalDateTime fechaEvento
) {
}
