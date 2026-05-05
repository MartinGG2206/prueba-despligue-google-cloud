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

import com.agrotech.api.dto.common.LoteRequest;
import com.agrotech.api.dto.common.LoteResponse;
import com.agrotech.api.service.LoteService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/lotes")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class LoteController {

    private final LoteService loteService;

    @GetMapping
    public List<LoteResponse> findAll() {
        return loteService.findAll();
    }

    @GetMapping("/{id}")
    public LoteResponse findById(@PathVariable Long id) {
        return loteService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoteResponse create(@Valid @RequestBody LoteRequest request) {
        return loteService.create(request);
    }

    @PutMapping("/{id}")
    public LoteResponse update(@PathVariable Long id, @Valid @RequestBody LoteRequest request) {
        return loteService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        loteService.delete(id);
    }
}
