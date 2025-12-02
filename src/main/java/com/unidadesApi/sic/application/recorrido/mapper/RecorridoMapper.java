package com.unidadesApi.sic.application.recorrido.mapper;

import org.springframework.stereotype.Service;

import com.unidadesApi.sic.application.mapper.TMapper;
import com.unidadesApi.sic.application.recorrido.dto.response.RecorridoResponse;
import com.unidadesApi.sic.domain.recorrido.model.Recorrido;

@Service
public class RecorridoMapper extends TMapper<Recorrido, RecorridoResponse> {

    public RecorridoMapper() {
        super.setClassTypes(Recorrido.class, RecorridoResponse.class);
    }
}
