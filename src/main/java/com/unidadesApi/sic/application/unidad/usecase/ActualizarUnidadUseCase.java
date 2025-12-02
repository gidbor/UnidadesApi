package com.unidadesApi.sic.application.unidad.usecase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.unidad.dto.feign.PlCiudadDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlDepartamentoDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlPaisDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlTipoUnidadDTO;
import com.unidadesApi.sic.application.unidad.dto.request.CrearUnidadRequest;
import com.unidadesApi.sic.application.unidad.dto.response.UnidadResponse;
import com.unidadesApi.sic.application.unidad.mapper.UnidadAtencionMapper;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;
import com.unidadesApi.sic.infrastructure.unidad.feignClient.ParametricasApiFeignClient;
import com.unidadesApi.sic.shared.exception.ParametricaNotFoundException;
import com.unidadesApi.sic.shared.exception.UnidadAlreadyExistsException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActualizarUnidadUseCase {

    private final UnidadService unidadService;
    private final UnidadAtencionMapper unidadAtencionMapper;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional
    public UnidadResponse ejecutar(Long idUnidadAtencion, CrearUnidadRequest request) {

        // 0. Buscar la unidad existente
        UnidadAtencion unidadExistente = unidadService.buscarPorId(idUnidadAtencion);
        if (unidadExistente == null) {
            // TODO Incluir excepciones
            throw new IllegalArgumentException("La unidad de atención con id " + idUnidadAtencion + " no existe.");
        }

        if (unidadService.existePorNombreEnOtraUnidad(
            request.getNombreUnidadAtencion(),
            idUnidadAtencion)) {
        throw new UnidadAlreadyExistsException(request.getNombreUnidadAtencion());
        }

        // 1. Validaciones/consultas a catálogos (paramétricas)
        try {
        PlTipoUnidadDTO tipoUnidad = parametricasApiFeignClient.getTipoUnidad(request.getIdTipoUnidad());
        PlPaisDTO pais = parametricasApiFeignClient.getPais(request.getIdPais());
        PlDepartamentoDTO departamento = parametricasApiFeignClient.getDepartamento(request.getIdDepartamento());
        PlCiudadDTO ciudad = parametricasApiFeignClient.getCiudad(request.getIdCiudad());

        // 2. Actualizar campos de la entidad existente
        unidadExistente.setNombreUnidadAtencion(request.getNombreUnidadAtencion());
        unidadExistente.setDescripcionUnidadAtencion(request.getDescripcionUnidadAtencion());

        unidadExistente.setIdTipoUnidad(tipoUnidad.getIdTipoUnidad());
        unidadExistente.setIdPais(pais.getIdPais());
        unidadExistente.setIdDepartamento(departamento.getIdDepartamento());
        unidadExistente.setIdCiudad(ciudad.getIdCiudad());
        unidadExistente.setIdLocalidad(request.getIdLocalidad());

        unidadExistente.setDireccion(request.getDireccion());
        unidadExistente.setCorreoElectronico(request.getCorreoElectronico());
        unidadExistente.setTelefono(request.getTelefono());

        unidadExistente.setIdCoordinador(request.getIdCoordinador());
        unidadExistente.setNombreCoordinador(request.getNombreCoordinador());

        
        if (request.getEstado() != null) {
            unidadExistente.setEstado(request.getEstado());
        }

        // TODO: No cambiar la fecha de creación
        //unidadExistente.setFechaCreacion(OffsetDateTime.now());

        // 3. Persistencia vía SERVICE
        UnidadAtencion unidadActualizada = unidadService.actualizar(unidadExistente);

        // 4. Mapeo a respuesta
        return unidadAtencionMapper.toDto(unidadActualizada);
        } catch (FeignException.NotFound e) {
        throw new ParametricaNotFoundException(
            "Alguno de los catálogos enviados no existe en Paramétricas. " +
            "Verifique tipoUnidad, país, departamento y ciudad."
        );
        } catch (FeignException e) {
        // Cualquier otro error desde Paramétricas lo tratamos también como 400
        throw new ParametricaNotFoundException(
            "Error al consultar las paramétricas: " + e.getMessage());
        }
    }
}
