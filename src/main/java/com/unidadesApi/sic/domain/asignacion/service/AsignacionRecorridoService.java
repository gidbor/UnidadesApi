package com.unidadesApi.sic.domain.asignacion.service;

import java.util.List;
import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;

public interface AsignacionRecorridoService {

    AsignacionRecorrido guardar(AsignacionRecorrido asignacion);
    AsignacionRecorrido buscarPorId(Long idAsignacion);
    List<AsignacionRecorrido> listarPorRecorrido(Long idRecorrido);
    List<AsignacionRecorrido> listarTodas();
    boolean existePorRecorridoYFuncionario(Long idRecorrido, Long idFuncionario);
    List<AsignacionRecorrido> listarPorFuncionario(Long idFuncionario);
}
