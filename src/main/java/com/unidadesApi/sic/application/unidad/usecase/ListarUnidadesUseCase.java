package com.unidadesApi.sic.application.unidad.usecase;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.unidad.dto.response.UnidadResponse;
import com.unidadesApi.sic.application.unidad.mapper.UnidadAtencionMapper;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListarUnidadesUseCase {

    @Autowired
    private final UnidadService unidadService;

    @Autowired
    private final UnidadAtencionMapper unidadAtencionMapper;

    /**
     * Lista unidades de atención.
     * Si idTipoUnidad es null → lista todas.
     * Si tiene valor → lista solo las de ese tipo.
     */
    @Transactional(readOnly = true)
    public List<UnidadResponse> ejecutar(Long idTipoUnidad) {
         List<UnidadAtencion> unidades;

        if (idTipoUnidad != null) {
            unidades = unidadService.listarPorTipo(idTipoUnidad);
        } else {
            unidades = unidadService.listarTodas();
        }

        return unidadAtencionMapper.toDtoList(unidades);
    }
}