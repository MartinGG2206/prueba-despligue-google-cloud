package com.agrotech.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrotech.api.entity.Finca;

public interface FincaRepository extends JpaRepository<Finca, Long> {
}
