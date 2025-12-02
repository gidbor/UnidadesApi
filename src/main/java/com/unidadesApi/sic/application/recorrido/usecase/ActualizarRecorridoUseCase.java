package com.unidadesApi.sic.application.recorrido.usecase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.recorrido.dto.request.CrearRecorridoRequest;
import com.unidadesApi.sic.application.recorrido.dto.response.RecorridoResponse;
import com.unidadesApi.sic.application.recorrido.mapper.RecorridoMapper;
import com.unidadesApi.sic.domain.recorrido.model.Recorrido;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoDomainService;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoService;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;
import com.unidadesApi.sic.infrastructure.unidad.feignClient.ParametricasApiFeignClient;
import com.unidadesApi.sic.shared.exception.ParametricaNotFoundException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActualizarRecorridoUseCase {

    private final RecorridoService recorridoService;
    private final UnidadService unidadService;
    private final RecorridoMapper recorridoMapper;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional
    public RecorridoResponse ejecutar(Long idRecorrido, CrearRecorridoRequest request) {

        // 0. Buscar recorrido existente
        Recorrido recorridoExistente = recorridoService.buscarPorId(idRecorrido);
        if (recorridoExistente == null) {
            throw new IllegalArgumentException("El recorrido con id " + idRecorrido + " no existe.");
        }

        // 1. Validar unidad y obtener nombre (por si cambian la unidad)
        UnidadAtencion unidad = unidadService.buscarPorId(request.getIdUnidadAtencion());
        if (unidad == null) {
            throw new IllegalArgumentException(
                    "La unidad de atención con id " + request.getIdUnidadAtencion() + " no existe.");
        }

        // 2. Validar paramétricas
        try {
            parametricasApiFeignClient.getPais(request.getIdPais());
            parametricasApiFeignClient.getDepartamento(request.getIdDepartamento());
            parametricasApiFeignClient.getCiudad(request.getIdCiudad());
        } catch (FeignException.NotFound e) {
            throw new ParametricaNotFoundException(
                    "Alguno de los catálogos enviados (país, departamento, ciudad, localidad) no existe en Paramétricas.");
        } catch (FeignException e) {
            throw new ParametricaNotFoundException(
                    "Error al consultar las paramétricas para el recorrido: " + e.getMessage());
        }

        // 3. Actualizar campos
        recorridoExistente.setIdUnidadAtencion(request.getIdUnidadAtencion());
        recorridoExistente.setDireccionDestino(request.getDireccionDestino());

        recorridoExistente.setIdPais(request.getIdPais());
        recorridoExistente.setIdDepartamento(request.getIdDepartamento());
        recorridoExistente.setIdCiudad(request.getIdCiudad());
        recorridoExistente.setIdLocalidad(request.getIdLocalidad());

        recorridoExistente.setFechaDestinoInicial(request.getFechaDestinoInicial());
        recorridoExistente.setFechaDestinoFinal(request.getFechaDestinoFinal());

        // 4. Manejo del estado (Prioridad backend)
        if (request.getEstado() != null) {
         // El usuario decidió el estado en el front → 
        recorridoExistente.setEstado(request.getEstado());
        } else {
        // No vino estado → lo recalculamos según fechas
        BigDecimal estadoCalculado = RecorridoDomainService.calcularEstado(
            request.getFechaDestinoInicial(),
            request.getFechaDestinoFinal(),
            OffsetDateTime.now()
        );
        recorridoExistente.setEstado(estadoCalculado);
        }

        // 5. ¿Es recorrido nuevo? (Boolean → 'S'/'N')
        recorridoExistente.setEsRecorridoNuevo(
                Boolean.TRUE.equals(request.getEsRecorridoNuevo()) ? "S" : "N"
        );

        // 6. Guardar cambios
        Recorrido actualizado = recorridoService.guardar(recorridoExistente);

        // 7. Mapear response y completar nombre de unidad
        RecorridoResponse response = recorridoMapper.toDto(actualizado);
        response.setNombreUnidadAtencion(unidad.getNombreUnidadAtencion());

        return response;
    }
}
