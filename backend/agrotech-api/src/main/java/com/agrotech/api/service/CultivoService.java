package com.agrotech.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agrotech.api.dto.common.CultivoRequest;
import com.agrotech.api.dto.common.CultivoResponse;
import com.agrotech.api.entity.Cultivo;
import com.agrotech.api.entity.Finca;
import com.agrotech.api.exception.BusinessException;
import com.agrotech.api.exception.ResourceNotFoundException;
import com.agrotech.api.repository.CultivoRepository;
import com.agrotech.api.repository.LoteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CultivoService {

    private final CultivoRepository cultivoRepository;
    private final FincaService fincaService;
    private final LoteRepository loteRepository;

    @Transactional(readOnly = true)
    public List<CultivoResponse> findAll() {
        return cultivoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CultivoResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public CultivoResponse create(CultivoRequest request) {
        Finca finca = fincaService.getEntity(request.fincaId());
        Cultivo cultivo = cultivoRepository.save(Cultivo.builder()
                .nombre(request.nombre().trim())
                .tipo(request.tipo().trim())
                .fechaSiembra(request.fechaSiembra())
                .estado(request.estado().trim())
                .finca(finca)
                .build());
        return toResponse(cultivo);
    }

    @Transactional
    public CultivoResponse update(Long id, CultivoRequest request) {
        Cultivo cultivo = getEntity(id);
        cultivo.setNombre(request.nombre().trim());
        cultivo.setTipo(request.tipo().trim());
        cultivo.setFechaSiembra(request.fechaSiembra());
        cultivo.setEstado(request.estado().trim());
        cultivo.setFinca(fincaService.getEntity(request.fincaId()));
        return toResponse(cultivoRepository.save(cultivo));
    }

    @Transactional
    public void delete(Long id) {
        if (loteRepository.countByCultivoId(id) > 0) {
            throw new BusinessException("No se puede eliminar el cultivo porque tiene lotes asociados.");
        }
        cultivoRepository.delete(getEntity(id));
    }

    public Cultivo getEntity(Long id) {
        return cultivoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cultivo no encontrado con id " + id));
    }

    private CultivoResponse toResponse(Cultivo cultivo) {
        return new CultivoResponse(
                cultivo.getId(),
                cultivo.getNombre(),
                cultivo.getTipo(),
                cultivo.getFechaSiembra(),
                cultivo.getEstado(),
                cultivo.getFinca().getId(),
                cultivo.getFinca().getNombre()
        );
    }
}
