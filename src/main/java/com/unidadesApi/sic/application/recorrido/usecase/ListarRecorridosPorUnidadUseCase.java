package com.unidadesApi.sic.application.recorrido.usecase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.recorrido.dto.response.RecorridoResponse;
import com.unidadesApi.sic.application.recorrido.mapper.RecorridoMapper;
import com.unidadesApi.sic.domain.recorrido.model.Recorrido;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoDomainService;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoService;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListarRecorridosPorUnidadUseCase {

    private final RecorridoService recorridoService;
    private final RecorridoMapper recorridoMapper;
    private final UnidadService unidadService;

    @Transactional(readOnly = true)
    public List<RecorridoResponse> ejecutar(Long idUnidadAtencion) {

        // 1. opcional: validar que la unidad exista
        UnidadAtencion unidad = unidadService.buscarPorId(idUnidadAtencion);
        if (unidad == null) {
            throw new IllegalArgumentException(
                    "La unidad de atención con id " + idUnidadAtencion + " no existe.");
        }

        // 2. obtener recorridos
        List<Recorrido> recorridos = recorridoService.listarPorUnidad(idUnidadAtencion);

        // 3. Recalcular estado según fechas y ahora,
        //    y si cambió, actualizar en BD
        OffsetDateTime ahora = OffsetDateTime.now();

        for (Recorrido r : recorridos) {
            BigDecimal estadoCalculado = RecorridoDomainService.calcularEstado(
                    r.getFechaDestinoInicial(),
                    r.getFechaDestinoFinal(),
                    ahora
            );

            if (!estadoCalculado.equals(r.getEstado())) {
                r.setEstado(estadoCalculado);
                recorridoService.guardar(r); // sincroniza BD con la lógica de negocio
            }
        }

        // 4. mapear y completar nombre de unidad en cada DTO
        List<RecorridoResponse> responseList = recorridoMapper.toDtoList(recorridos);
        responseList.forEach(r -> r.setNombreUnidadAtencion(unidad.getNombreUnidadAtencion()));

        return responseList;
    }
}
