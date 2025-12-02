package com.unidadesApi.sic.infrastructure.recorrido.impl;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.unidadesApi.sic.domain.recorrido.model.Recorrido;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoService;
import com.unidadesApi.sic.infrastructure.recorrido.repository.RecorridoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecorridoServiceImpl implements RecorridoService {

    private final RecorridoRepository recorridoRepository;

    @Override
    public Recorrido guardar(Recorrido recorrido) {
        return recorridoRepository.save(recorrido);
    }

    @Override
    public Recorrido buscarPorId(Long idRecorrido) {
        return recorridoRepository.findById(idRecorrido).orElse(null);
    }

    @Override
    public List<Recorrido> listarPorUnidad(Long idUnidadAtencion) {
        return recorridoRepository.findByIdUnidadAtencion(idUnidadAtencion);
    }

    @Override
    public List<Recorrido> listarTodos() {
        return recorridoRepository.findAll();
    }

    @Override
    public Recorrido buscarPorUnidadDestinoYFechas(Long idUnidadAtencion,
                                               String direccionDestino,
                                               OffsetDateTime fechaInicio,
                                               OffsetDateTime fechaFin) {
    return recorridoRepository
            .findByIdUnidadAtencionAndDireccionDestinoAndFechaDestinoInicialAndFechaDestinoFinal(
                    idUnidadAtencion, direccionDestino, fechaInicio, fechaFin)
            .orElse(null);
    }
}
