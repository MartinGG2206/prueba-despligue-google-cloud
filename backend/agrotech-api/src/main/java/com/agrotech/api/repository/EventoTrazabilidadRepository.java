package com.agrotech.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrotech.api.entity.EventoTrazabilidad;

public interface EventoTrazabilidadRepository extends JpaRepository<EventoTrazabilidad, Long> {
    List<EventoTrazabilidad> findByLoteIdOrderByFechaEventoDesc(Long loteId);
    long countByLoteId(Long loteId);
}
