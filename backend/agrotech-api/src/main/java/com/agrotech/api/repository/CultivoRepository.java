package com.agrotech.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrotech.api.entity.Cultivo;

public interface CultivoRepository extends JpaRepository<Cultivo, Long> {
    long countByFincaId(Long fincaId);
}
