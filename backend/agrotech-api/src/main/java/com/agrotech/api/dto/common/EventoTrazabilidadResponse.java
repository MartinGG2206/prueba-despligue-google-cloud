package com.agrotech.api.dto.common;

import java.time.LocalDateTime;

public record EventoTrazabilidadResponse(
        Long id,
        Long loteId,
        String loteCodigo,
        String tipoEvento,
        String descripcion,
        String responsable,
        LocalDateTime fechaEvento,
        Long bloqueId,
        Long bloqueIndice,
        String bloqueHash
) {
}
