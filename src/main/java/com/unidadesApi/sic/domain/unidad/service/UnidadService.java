package com.unidadesApi.sic.domain.unidad.service;

import java.util.List;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;

public interface UnidadService {

    UnidadAtencion guardar(UnidadAtencion unidad);
    UnidadAtencion actualizar(UnidadAtencion unidad);
    UnidadAtencion buscarPorId(Long id);

    List<UnidadAtencion> listarTodas();
    List<UnidadAtencion> listarActivas();
    List<UnidadAtencion> listarPorTipo(Long idTipoUnidad);
    List<UnidadAtencion> listarActivasPorTipo(Long idTipoUnidad);

    boolean existePorNombre(String nombreUnidad);

    boolean existePorNombreEnOtraUnidad(String nombreUnidad, Long idUnidadAtencion);

    // TODO:  Más adelante añadir filtros: por ciudad, por tipo, por estado, etc.
}
