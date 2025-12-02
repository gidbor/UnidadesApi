package com.unidadesApi.sic.application.recorrido.usecase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
public class ListarRecorridosUseCase {

    private final RecorridoService recorridoService;
    private final RecorridoMapper recorridoMapper;
    private final UnidadService unidadService;

    @Transactional
    public List<RecorridoResponse> ejecutar() {

        // 1. Traer todos los recorridos
        List<Recorrido> recorridos = recorridoService.listarTodos();

        if (recorridos.isEmpty()) {
            return List.of();
        }

        // 2. Recalcular estado y sincronizar en BD si cambió
        OffsetDateTime ahora = OffsetDateTime.now();

        // TODO: Validar si se implementa un job en BD
        for (Recorrido r : recorridos) {
            BigDecimal estadoCalculado = RecorridoDomainService.calcularEstado(
                    r.getFechaDestinoInicial(),
                    r.getFechaDestinoFinal(),
                    ahora
            );

            if (!estadoCalculado.equals(r.getEstado())) {
                r.setEstado(estadoCalculado);
                recorridoService.guardar(r);
            }
        }

        // 3. Mapear a DTO
        List<RecorridoResponse> responseList = recorridoMapper.toDtoList(recorridos);

        // 4. Completar nombre de la unidad para cada recorrido,
        //    usando un pequeño cache en memoria para no pegar a BD por cada uno.
        Map<Long, String> cacheNombresUnidad = new HashMap<>();

        for (RecorridoResponse dto : responseList) {
            Long idUnidad = dto.getIdUnidadAtencion();
            if (idUnidad == null) {
                continue;
            }

            String nombreUnidad = cacheNombresUnidad.get(idUnidad);
            if (nombreUnidad == null) {
                UnidadAtencion unidad = unidadService.buscarPorId(idUnidad);
                if (unidad != null) {
                    nombreUnidad = unidad.getNombreUnidadAtencion();
                    cacheNombresUnidad.put(idUnidad, nombreUnidad);
                }
            }

            dto.setNombreUnidadAtencion(nombreUnidad);
        }

        return responseList;
    }
}
