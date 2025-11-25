package com.unidadesApi.sic.application.unidad.usecase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.unidad.dto.response.UnidadResponse;
import com.unidadesApi.sic.application.unidad.mapper.UnidadAtencionMapper;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListarUnidadesActivasUseCase {

    private final UnidadService unidadService;
    private final UnidadAtencionMapper unidadAtencionMapper;

    @Transactional(readOnly = true)
    public List<UnidadResponse> ejecutar(Long idTipoUnidad) {

        List<UnidadAtencion> activas;
        // activas + filtro opcional por tipo
        activas = unidadService.listarActivasPorTipo(idTipoUnidad);
        return unidadAtencionMapper.toDtoList(activas);
    }
}