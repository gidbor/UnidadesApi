package com.unidadesApi.sic.application.asignacion.mapper;

import org.springframework.stereotype.Service;

import com.unidadesApi.sic.application.asignacion.dto.response.AsignacionRecorridoResponse;
import com.unidadesApi.sic.application.mapper.TMapper;
import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;

@Service
public class AsignacionRecorridoMapper extends TMapper<AsignacionRecorrido, AsignacionRecorridoResponse> {

    public AsignacionRecorridoMapper() {
        super.setClassTypes(AsignacionRecorrido.class, AsignacionRecorridoResponse.class);
    }
}
