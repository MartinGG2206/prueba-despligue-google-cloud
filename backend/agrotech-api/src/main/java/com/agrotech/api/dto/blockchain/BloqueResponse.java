package com.agrotech.api.dto.blockchain;

import java.time.Instant;

public record BloqueResponse(
        Long id,
        Long indice,
        Instant timestamp,
        Long loteId,
        Long eventoId,
        String data,
        String previousHash,
        String hash
) {
}
