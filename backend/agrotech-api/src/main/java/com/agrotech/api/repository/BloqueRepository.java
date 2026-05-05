package com.agrotech.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrotech.api.entity.Bloque;

public interface BloqueRepository extends JpaRepository<Bloque, Long> {
    List<Bloque> findAllByOrderByIndiceAsc();
    Optional<Bloque> findTopByOrderByIndiceDesc();
    Optional<Bloque> findByEventoId(Long eventoId);
}
