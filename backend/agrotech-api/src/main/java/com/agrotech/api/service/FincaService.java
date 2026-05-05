package com.agrotech.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agrotech.api.dto.common.FincaRequest;
import com.agrotech.api.dto.common.FincaResponse;
import com.agrotech.api.entity.Finca;
import com.agrotech.api.exception.BusinessException;
import com.agrotech.api.exception.ResourceNotFoundException;
import com.agrotech.api.repository.CultivoRepository;
import com.agrotech.api.repository.FincaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FincaService {

    private final FincaRepository fincaRepository;
    private final CultivoRepository cultivoRepository;

    @Transactional(readOnly = true)
    public List<FincaResponse> findAll() {
        return fincaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FincaResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public FincaResponse create(FincaRequest request) {
        Finca finca = fincaRepository.save(Finca.builder()
                .nombre(request.nombre().trim())
                .ubicacion(request.ubicacion().trim())
                .propietario(request.propietario().trim())
                .build());
        return toResponse(finca);
    }

    @Transactional
    public FincaResponse update(Long id, FincaRequest request) {
        Finca finca = getEntity(id);
        finca.setNombre(request.nombre().trim());
        finca.setUbicacion(request.ubicacion().trim());
        finca.setPropietario(request.propietario().trim());
        return toResponse(fincaRepository.save(finca));
    }

    @Transactional
    public void delete(Long id) {
        if (cultivoRepository.countByFincaId(id) > 0) {
            throw new BusinessException("No se puede eliminar la finca porque tiene cultivos asociados.");
        }
        fincaRepository.delete(getEntity(id));
    }

    public Finca getEntity(Long id) {
        return fincaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Finca no encontrada con id " + id));
    }

    private FincaResponse toResponse(Finca finca) {
        return new FincaResponse(finca.getId(), finca.getNombre(), finca.getUbicacion(), finca.getPropietario());
    }
}
