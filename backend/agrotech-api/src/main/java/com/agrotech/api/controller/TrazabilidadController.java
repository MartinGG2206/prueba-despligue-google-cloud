package com.agrotech.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.agrotech.api.dto.common.EventoTrazabilidadRequest;
import com.agrotech.api.dto.common.EventoTrazabilidadResponse;
import com.agrotech.api.service.TrazabilidadService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/trazabilidad")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class TrazabilidadController {

    private final TrazabilidadService trazabilidadService;

    @PostMapping("/evento")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoTrazabilidadResponse registerEvent(@Valid @RequestBody EventoTrazabilidadRequest request) {
        return trazabilidadService.registerEvent(request);
    }

    @GetMapping("/lote/{loteId}")
    public List<EventoTrazabilidadResponse> historyByLote(@PathVariable Long loteId) {
        return trazabilidadService.findByLote(loteId);
    }
}
