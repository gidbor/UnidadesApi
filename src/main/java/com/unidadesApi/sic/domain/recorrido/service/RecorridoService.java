package com.unidadesApi.sic.domain.recorrido.service;

import java.time.OffsetDateTime;
import java.util.List;

import com.unidadesApi.sic.domain.recorrido.model.Recorrido;

public interface RecorridoService {

    Recorrido guardar(Recorrido recorrido);

    Recorrido buscarPorId(Long idRecorrido);

    List<Recorrido> listarPorUnidad(Long idUnidadAtencion);

    List<Recorrido> listarTodos();

    Recorrido buscarPorUnidadDestinoYFechas(Long idUnidadAtencion,
                                            String direccionDestino,
                                            OffsetDateTime fechaInicio,
                                            OffsetDateTime fechaFin);
}
