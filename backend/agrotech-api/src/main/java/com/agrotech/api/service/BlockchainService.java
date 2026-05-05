package com.agrotech.api.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agrotech.api.dto.blockchain.BlockchainValidationResponse;
import com.agrotech.api.dto.blockchain.BloqueResponse;
import com.agrotech.api.entity.Bloque;
import com.agrotech.api.entity.EventoTrazabilidad;
import com.agrotech.api.entity.Lote;
import com.agrotech.api.repository.BloqueRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BlockchainService {

    private final BloqueRepository bloqueRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public Bloque createBlock(Lote lote, EventoTrazabilidad evento) {
        Bloque previous = bloqueRepository.findTopByOrderByIndiceDesc().orElse(null);
        long nextIndex = previous == null ? 0L : previous.getIndice() + 1;
        String previousHash = previous == null ? "0" : previous.getHash();
        Instant now = normalizeTimestamp(Instant.now());
        String data = buildData(lote, evento);

        Bloque bloque = Bloque.builder()
                .indice(nextIndex)
                .timestamp(now)
                .loteId(lote.getId())
                .eventoId(evento.getId())
                .data(data)
                .previousHash(previousHash)
                .build();

        bloque.setHash(calculateHash(bloque));
        return bloqueRepository.save(bloque);
    }

    @Transactional(readOnly = true)
    public List<BloqueResponse> findAll() {
        return bloqueRepository.findAllByOrderByIndiceAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BlockchainValidationResponse validateIntegrity() {
        List<Bloque> blocks = bloqueRepository.findAllByOrderByIndiceAsc();
        if (blocks.isEmpty()) {
            return new BlockchainValidationResponse(true, "La cadena no tiene bloques y se considera valida.", 0);
        }

        for (int i = 0; i < blocks.size(); i++) {
            Bloque current = blocks.get(i);
            String recalculatedHash = calculateHash(current);
            if (!current.getHash().equals(recalculatedHash)) {
                return new BlockchainValidationResponse(false,
                        "El bloque indice %d tiene un hash invalido.".formatted(current.getIndice()),
                        blocks.size());
            }

            if (i == 0) {
                if (!"0".equals(current.getPreviousHash())) {
                    return new BlockchainValidationResponse(false,
                            "El bloque genesis debe tener previousHash igual a 0.",
                            blocks.size());
                }
            } else {
                Bloque previous = blocks.get(i - 1);
                if (!current.getPreviousHash().equals(previous.getHash())) {
                    return new BlockchainValidationResponse(false,
                            "El bloque indice %d no coincide con el hash del bloque anterior."
                                    .formatted(current.getIndice()),
                            blocks.size());
                }
            }
        }

        return new BlockchainValidationResponse(true, "La cadena es integra y valida.", blocks.size());
    }

    public String calculateHash(Bloque bloque) {
        String content = "%d|%s|%d|%d|%s|%s".formatted(
                bloque.getIndice(),
                normalizeTimestamp(bloque.getTimestamp()),
                bloque.getLoteId(),
                bloque.getEventoId(),
                bloque.getData(),
                bloque.getPreviousHash()
        );
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible.", ex);
        }
    }

    private String buildData(Lote lote, EventoTrazabilidad evento) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("loteId", lote.getId());
        payload.put("loteCodigo", lote.getCodigo());
        payload.put("cultivo", lote.getCultivo().getNombre());
        payload.put("tipoEvento", evento.getTipoEvento());
        payload.put("descripcion", evento.getDescripcion());
        payload.put("responsable", evento.getResponsable());
        payload.put("fechaEvento", evento.getFechaEvento());

        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("No fue posible serializar el bloque.", ex);
        }
    }

    private Instant normalizeTimestamp(Instant timestamp) {
        return timestamp.truncatedTo(ChronoUnit.MICROS);
    }

    private BloqueResponse toResponse(Bloque bloque) {
        return new BloqueResponse(
                bloque.getId(),
                bloque.getIndice(),
                bloque.getTimestamp(),
                bloque.getLoteId(),
                bloque.getEventoId(),
                bloque.getData(),
                bloque.getPreviousHash(),
                bloque.getHash()
        );
    }
}
