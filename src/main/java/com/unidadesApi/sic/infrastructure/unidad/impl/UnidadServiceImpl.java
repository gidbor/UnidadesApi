package com.unidadesApi.sic.infrastructure.unidad.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;
import com.unidadesApi.sic.infrastructure.unidad.repository.UnidadAtencionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UnidadServiceImpl implements UnidadService {

    @Autowired
    private final UnidadAtencionRepository unidadAtencionRepository;

    @Override
    public UnidadAtencion guardar(UnidadAtencion unidad) {
        return unidadAtencionRepository.save(unidad);
    }

    @Override
    public UnidadAtencion actualizar(UnidadAtencion unidad) {
        return unidadAtencionRepository.save(unidad);
    }

    @Override
    public UnidadAtencion buscarPorId(Long id) {
        return unidadAtencionRepository.findById(id).orElse(null);
    }

    @Override
    public List<UnidadAtencion> listarTodas() {
        return unidadAtencionRepository.findAll();
    }

    @Override
    public List<UnidadAtencion> listarActivas() {
        return unidadAtencionRepository.findByEstado(BigDecimal.ONE);
    }

    @Override
    public List<UnidadAtencion> listarPorTipo(Long idTipoUnidad) {
        return unidadAtencionRepository.findByIdTipoUnidadOptional(idTipoUnidad);
    }

    @Override
    public List<UnidadAtencion> listarActivasPorTipo(Long idTipoUnidad) {
        return unidadAtencionRepository.findActivasByTipoOptional(BigDecimal.ONE, idTipoUnidad);
    }

    @Override
    public boolean existePorNombre(String nombreUnidad) {
    return unidadAtencionRepository.existsByNombreUnidadAtencionIgnoreCase(nombreUnidad);
    }

    @Override
    public boolean existePorNombreEnOtraUnidad(String nombreUnidad, Long idUnidadAtencion) {
        return unidadAtencionRepository
                .existsByNombreUnidadAtencionIgnoreCaseAndIdUnidadAtencionNot(
                        nombreUnidad,
                        idUnidadAtencion
                );
    }
}
