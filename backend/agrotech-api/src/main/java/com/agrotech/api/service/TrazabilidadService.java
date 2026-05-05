package com.agrotech.api.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agrotech.api.dto.common.EventoTrazabilidadRequest;
import com.agrotech.api.dto.common.EventoTrazabilidadResponse;
import com.agrotech.api.entity.Bloque;
import com.agrotech.api.entity.EventoTrazabilidad;
import com.agrotech.api.entity.Lote;
import com.agrotech.api.repository.BloqueRepository;
import com.agrotech.api.repository.EventoTrazabilidadRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrazabilidadService {

    private final EventoTrazabilidadRepository eventoTrazabilidadRepository;
    private final LoteService loteService;
    private final BlockchainService blockchainService;
    private final BloqueRepository bloqueRepository;

    @Transactional
    public EventoTrazabilidadResponse registerEvent(EventoTrazabilidadRequest request) {
        Lote lote = loteService.getEntity(request.loteId());
        EventoTrazabilidad event = eventoTrazabilidadRepository.save(EventoTrazabilidad.builder()
                .lote(lote)
                .tipoEvento(request.tipoEvento().trim())
                .descripcion(request.descripcion().trim())
                .responsable(request.responsable().trim())
                .fechaEvento(request.fechaEvento() != null ? request.fechaEvento() : LocalDateTime.now())
                .build());

        Bloque bloque = blockchainService.createBlock(lote, event);
        return toResponse(event, bloque);
    }

    @Transactional(readOnly = true)
    public List<EventoTrazabilidadResponse> findByLote(Long loteId) {
        loteService.getEntity(loteId);
        return eventoTrazabilidadRepository.findByLoteIdOrderByFechaEventoDesc(loteId).stream()
                .map(event -> toResponse(event, bloqueRepository.findByEventoId(event.getId()).orElse(null)))
                .toList();
    }

    private EventoTrazabilidadResponse toResponse(EventoTrazabilidad event, Bloque bloque) {
        return new EventoTrazabilidadResponse(
                event.getId(),
                event.getLote().getId(),
                event.getLote().getCodigo(),
                event.getTipoEvento(),
                event.getDescripcion(),
                event.getResponsable(),
                event.getFechaEvento(),
                bloque != null ? bloque.getId() : null,
                bloque != null ? bloque.getIndice() : null,
                bloque != null ? bloque.getHash() : null
        );
    }
}
