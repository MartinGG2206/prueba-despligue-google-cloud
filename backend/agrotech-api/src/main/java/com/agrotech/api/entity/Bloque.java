package com.agrotech.api.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(indexes = {
        @Index(name = "idx_bloque_indice", columnList = "indice", unique = true)
})
public class Bloque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long indice;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private Long loteId;

    @Column(nullable = false)
    private Long eventoId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String data;

    @Column(nullable = false, length = 128)
    private String previousHash;

    @Column(nullable = false, length = 128)
    private String hash;
}
