package com.unidadesApi.sic.application.asignacion.usecase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.asignacion.dto.request.CrearAsignacionRecorridoRequest;
import com.unidadesApi.sic.application.asignacion.dto.response.AsignacionRecorridoResponse;
import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;
import com.unidadesApi.sic.domain.asignacion.service.AsignacionRecorridoService;
import com.unidadesApi.sic.domain.recorrido.model.Recorrido;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoDomainService;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoService;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;
import com.unidadesApi.sic.application.unidad.dto.feign.PlPaisDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlDepartamentoDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlCiudadDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlFuncionarioDTO;
import com.unidadesApi.sic.infrastructure.unidad.feignClient.ParametricasApiFeignClient;
import com.unidadesApi.sic.shared.exception.AsignacionRecorridoAlreadyExistsException;
import com.unidadesApi.sic.shared.exception.ParametricaNotFoundException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CrearAsignacionRecorridoUseCase {

    private static final BigDecimal ESTADO_ACTIVO = BigDecimal.ONE;

    private final AsignacionRecorridoService asignacionRecorridoService;
    private final RecorridoService recorridoService;
    private final UnidadService unidadService;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional
public AsignacionRecorridoResponse ejecutar(CrearAsignacionRecorridoRequest request) {

    // 1. Validar duplicidad (mismo recorrido + mismo funcionario)
    if (asignacionRecorridoService.existePorRecorridoYFuncionario(
            request.getIdRecorrido(), request.getIdFuncionario())) {
        throw new AsignacionRecorridoAlreadyExistsException(
                "Ya existe una asignación de este funcionario al recorrido seleccionado.");
    }

    // 2. Recuperar recorrido
    Recorrido recorrido = recorridoService.buscarPorId(request.getIdRecorrido());
    if (recorrido == null) {
        throw new IllegalArgumentException(
                "El recorrido con id " + request.getIdRecorrido() + " no existe.");
    }

    // 2.1 Recalcular estado del recorrido
    OffsetDateTime ahora = OffsetDateTime.now();
    BigDecimal estadoCalculado = RecorridoDomainService.calcularEstado(
            recorrido.getFechaDestinoInicial(),
            recorrido.getFechaDestinoFinal(),
            ahora
    );
    if (estadoCalculado.compareTo(recorrido.getEstado()) != 0) {
        recorrido.setEstado(estadoCalculado);
        recorridoService.guardar(recorrido);
    }

    // Solo se permite asignar a recorridos Activo (1) o Agendado (2)
    if (estadoCalculado.compareTo(BigDecimal.ONE) != 0
            && estadoCalculado.compareTo(BigDecimal.valueOf(2)) != 0) {
        throw new IllegalStateException(
                "Solo se pueden asignar funcionarios a recorridos activos o agendados.");
    }

    // 3. Validar unidad activa (se mantiene)
    UnidadAtencion unidad = unidadService.buscarPorId(recorrido.getIdUnidadAtencion());
    if (unidad == null) {
        throw new IllegalArgumentException(
                "La unidad de atención del recorrido no existe.");
    }
    if (unidad.getEstado() == null || unidad.getEstado().compareTo(BigDecimal.ONE) != 0) {
        throw new IllegalStateException(
                "Solo se pueden asignar funcionarios a recorridos de unidades activas.");
    }

    // 4. Consultar funcionario vía Paramétricas (solo validamos estado, no unidad)
    PlFuncionarioDTO funcionario;
    try {
        funcionario = parametricasApiFeignClient.getFuncionario(request.getIdFuncionario());
    } catch (FeignException.NotFound e) {
        throw new ParametricaNotFoundException(
            "El funcionario con id " + request.getIdFuncionario() + " no existe en Paramétricas.");
    } catch (FeignException e) {
        throw new ParametricaNotFoundException(
            "Error al consultar el funcionario en Paramétricas: " + e.getMessage());
    }

    // 4.1 Validar estado del funcionario (activo)
    if (funcionario.getEstado() == null
            || funcionario.getEstado().compareTo(BigDecimal.ONE) != 0) {
        throw new IllegalStateException(
                "Solo se pueden asignar funcionarios que se encuentren activos.");
    }

    // 5. Construir destinoUnidadAtencion (unidad + país + dpto + ciudad)
    String destinoUnidadAtencion = null;
    try {
        PlPaisDTO pais = parametricasApiFeignClient.getPais(recorrido.getIdPais());
        PlDepartamentoDTO dpto = parametricasApiFeignClient.getDepartamento(recorrido.getIdDepartamento());
        PlCiudadDTO ciudad = parametricasApiFeignClient.getCiudad(recorrido.getIdCiudad());

        destinoUnidadAtencion = String.join(" - ",
                unidad.getNombreUnidadAtencion(),
                pais.getNombrePais(),
                dpto.getNombreDepartamento(),
                ciudad.getNombreCiudad()
        );
    } catch (FeignException e) {
        // No rompemos la asignación si falla el catálogo
    }

    // 6. Crear y guardar asignación
    AsignacionRecorrido asignacion = new AsignacionRecorrido();
    asignacion.setIdRecorrido(recorrido.getIdRecorrido());
    asignacion.setIdFuncionario(request.getIdFuncionario());
    asignacion.setEstado(BigDecimal.ONE); // Asignación activa

    AsignacionRecorrido guardada = asignacionRecorridoService.guardar(asignacion);

    // 7. Armar response
    AsignacionRecorridoResponse response = new AsignacionRecorridoResponse();
    response.setIdAsignacionRecorrido(guardada.getIdAsignacionRecorrido());
    response.setIdRecorrido(recorrido.getIdRecorrido());
    response.setIdFuncionario(request.getIdFuncionario());

    response.setFuncionario(funcionario.getNombreFuncionario());
    response.setCargoFuncionario(funcionario.getCargoFuncionario());
    response.setEstadoUsuario(funcionario.getEstado());

    response.setNombreUnidadAtencion(unidad.getNombreUnidadAtencion());
    response.setDireccionDestino(recorrido.getDireccionDestino());
    response.setDestinoUnidadAtencion(destinoUnidadAtencion);

    response.setEstadoRecorrido(estadoCalculado);
    response.setEstadoAsignacion(guardada.getEstado());
    response.setFechaCreacion(guardada.getFechaCreacion());
    response.setFechaModificacion(guardada.getFechaModificacion());

    response.setNumeroDocumento(null); // por ahora sin documento

    return response;
    }
}
