package com.agrotech.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agrotech.api.dto.blockchain.BlockchainValidationResponse;
import com.agrotech.api.dto.blockchain.BloqueResponse;
import com.agrotech.api.service.BlockchainService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/blockchain")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class BlockchainController {

    private final BlockchainService blockchainService;

    @GetMapping
    public List<BloqueResponse> findAll() {
        return blockchainService.findAll();
    }

    @GetMapping("/validar")
    public BlockchainValidationResponse validate() {
        return blockchainService.validateIntegrity();
    }
}
