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
import com.unidadesApi.sic.shared.exception.RecorridoAlreadyExistsException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CrearRecorridoUseCase {

    private final RecorridoService recorridoService;
    private final UnidadService unidadService;
    private final RecorridoMapper recorridoMapper;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional
    public RecorridoResponse ejecutar(CrearRecorridoRequest request) {

        // 1. Validar que la unidad exista y obtener su nombre
        UnidadAtencion unidad = unidadService.buscarPorId(request.getIdUnidadAtencion());
        if (unidad == null) {
            throw new IllegalArgumentException(
                    "La unidad de atención con id " + request.getIdUnidadAtencion() + " no existe.");
        }

        // 2. Validar paramétricas (país, departamento, ciudad, localidad) vía Feign
        try {
            parametricasApiFeignClient.getPais(request.getIdPais());
            parametricasApiFeignClient.getDepartamento(request.getIdDepartamento());
            parametricasApiFeignClient.getCiudad(request.getIdCiudad());
            // TODO: Activar localidad en paramétricas:
            // parametricasApiFeignClient.getLocalidad(request.getIdLocalidad());
        } catch (FeignException.NotFound e) {
            throw new ParametricaNotFoundException(
                    "Alguno de los catálogos enviados (país, departamento, ciudad, localidad) no existe en Paramétricas.");
        } catch (FeignException e) {
            throw new ParametricaNotFoundException(
                    "Error al consultar las paramétricas para el recorrido: " + e.getMessage());
        }

         // 3. Verificar si ya existe un recorrido igual
        Recorrido existente = recorridoService.buscarPorUnidadDestinoYFechas(
            request.getIdUnidadAtencion(),
            request.getDireccionDestino(),
            request.getFechaDestinoInicial(),
            request.getFechaDestinoFinal()
         );

        if (existente != null) {
        // 409 con id del recorrido ya existente
        throw new RecorridoAlreadyExistsException(
            existente.getIdRecorrido(),
            "Ya existe un recorrido con los mismos datos para esta unidad."
        );
        }


        // 4. Construir la entidad Recorrido
        Recorrido recorrido = new Recorrido();

        recorrido.setIdUnidadAtencion(unidad.getIdUnidadAtencion());
        recorrido.setDireccionDestino(request.getDireccionDestino());

        recorrido.setIdPais(request.getIdPais());
        recorrido.setIdDepartamento(request.getIdDepartamento());
        recorrido.setIdCiudad(request.getIdCiudad());
        recorrido.setIdLocalidad(request.getIdLocalidad());

        recorrido.setFechaDestinoInicial(request.getFechaDestinoInicial());
        recorrido.setFechaDestinoFinal(request.getFechaDestinoFinal());

        // 5. Calcular estado según fechas y ahora
        BigDecimal estado = RecorridoDomainService.calcularEstado(
        request.getFechaDestinoInicial(),
        request.getFechaDestinoFinal(),
        OffsetDateTime.now()
        );
        recorrido.setEstado(estado);

        // 6. ¿El recorrido es nuevo? (Boolean → 'S' / 'N')
        recorrido.setEsRecorridoNuevo(Boolean.TRUE.equals(request.getEsRecorridoNuevo()) ? "S" : "N");

        // 7. Guardar y mapear respuesta
        Recorrido guardado = recorridoService.guardar(recorrido);
        RecorridoResponse response = recorridoMapper.toDto(guardado);

        // Usamos la entidad de unidad para completar el nombre
        response.setNombreUnidadAtencion(unidad.getNombreUnidadAtencion());

        return response;    
    }
}
