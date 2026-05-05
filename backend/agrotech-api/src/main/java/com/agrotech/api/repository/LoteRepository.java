package com.agrotech.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrotech.api.entity.Lote;

public interface LoteRepository extends JpaRepository<Lote, Long> {
    boolean existsByCodigoIgnoreCase(String codigo);
    long countByCultivoId(Long cultivoId);
}
