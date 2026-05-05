package com.agrotech.api.dto.blockchain;

public record BlockchainValidationResponse(
        boolean valid,
        String message,
        int totalBlocks
) {
}
