package com.agrotech.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agrotech.api.dto.common.LoteRequest;
import com.agrotech.api.dto.common.LoteResponse;
import com.agrotech.api.entity.Cultivo;
import com.agrotech.api.entity.Lote;
import com.agrotech.api.exception.BusinessException;
import com.agrotech.api.exception.ResourceNotFoundException;
import com.agrotech.api.repository.EventoTrazabilidadRepository;
import com.agrotech.api.repository.LoteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoteService {

    private final LoteRepository loteRepository;
    private final CultivoService cultivoService;
    private final EventoTrazabilidadRepository eventoTrazabilidadRepository;

    @Transactional(readOnly = true)
    public List<LoteResponse> findAll() {
        return loteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoteResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public LoteResponse create(LoteRequest request) {
        if (loteRepository.existsByCodigoIgnoreCase(request.codigo())) {
            throw new BusinessException("Ya existe un lote con el codigo indicado.");
        }
        Cultivo cultivo = cultivoService.getEntity(request.cultivoId());
        Lote lote = loteRepository.save(Lote.builder()
                .codigo(request.codigo().trim())
                .cultivo(cultivo)
                .area(request.area())
                .fechaCreacion(request.fechaCreacion())
                .estado(request.estado().trim())
                .build());
        return toResponse(lote);
    }

    @Transactional
    public LoteResponse update(Long id, LoteRequest request) {
        Lote lote = getEntity(id);
        if (!lote.getCodigo().equalsIgnoreCase(request.codigo()) &&
                loteRepository.existsByCodigoIgnoreCase(request.codigo())) {
            throw new BusinessException("Ya existe un lote con el codigo indicado.");
        }

        lote.setCodigo(request.codigo().trim());
        lote.setCultivo(cultivoService.getEntity(request.cultivoId()));
        lote.setArea(request.area());
        lote.setFechaCreacion(request.fechaCreacion());
        lote.setEstado(request.estado().trim());
        return toResponse(loteRepository.save(lote));
    }

    @Transactional
    public void delete(Long id) {
        if (eventoTrazabilidadRepository.countByLoteId(id) > 0) {
            throw new BusinessException("No se puede eliminar el lote porque tiene eventos de trazabilidad.");
        }
        loteRepository.delete(getEntity(id));
    }

    public Lote getEntity(Long id) {
        return loteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote no encontrado con id " + id));
    }

    private LoteResponse toResponse(Lote lote) {
        return new LoteResponse(
                lote.getId(),
                lote.getCodigo(),
                lote.getCultivo().getId(),
                lote.getCultivo().getNombre(),
                lote.getCultivo().getFinca().getNombre(),
                lote.getArea(),
                lote.getFechaCreacion(),
                lote.getEstado()
        );
    }
}
