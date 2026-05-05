package com.agrotech.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.agrotech.api.dto.common.CultivoRequest;
import com.agrotech.api.dto.common.CultivoResponse;
import com.agrotech.api.service.CultivoService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cultivos")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class CultivoController {

    private final CultivoService cultivoService;

    @GetMapping
    public List<CultivoResponse> findAll() {
        return cultivoService.findAll();
    }

    @GetMapping("/{id}")
    public CultivoResponse findById(@PathVariable Long id) {
        return cultivoService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CultivoResponse create(@Valid @RequestBody CultivoRequest request) {
        return cultivoService.create(request);
    }

    @PutMapping("/{id}")
    public CultivoResponse update(@PathVariable Long id, @Valid @RequestBody CultivoRequest request) {
        return cultivoService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        cultivoService.delete(id);
    }
}
