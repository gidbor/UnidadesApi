package com.unidadesApi.sic.application.asignacion.usecase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.asignacion.dto.request.EditarAsignacionRecorridoRequest;
import com.unidadesApi.sic.application.asignacion.dto.response.AsignacionRecorridoResponse;
import com.unidadesApi.sic.application.unidad.dto.feign.PlCiudadDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlDepartamentoDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlFuncionarioDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlPaisDTO;
import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;
import com.unidadesApi.sic.domain.asignacion.service.AsignacionRecorridoService;
import com.unidadesApi.sic.domain.recorrido.model.Recorrido;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoDomainService;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoService;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;
import com.unidadesApi.sic.infrastructure.unidad.feignClient.ParametricasApiFeignClient;
import com.unidadesApi.sic.shared.exception.AsignacionRecorridoAlreadyExistsException;
import com.unidadesApi.sic.shared.exception.ParametricaNotFoundException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EditarAsignacionRecorridoUseCase {

    private static final BigDecimal ESTADO_ACTIVO = BigDecimal.ONE;
    private static final BigDecimal ESTADO_AGENDADO = BigDecimal.valueOf(2);

    private final AsignacionRecorridoService asignacionRecorridoService;
    private final RecorridoService recorridoService;
    private final UnidadService unidadService;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional
    public AsignacionRecorridoResponse ejecutar(Long idAsignacion,
                                                EditarAsignacionRecorridoRequest request) {

        // 0. Recuperar asignación existente
        AsignacionRecorrido asignacion = asignacionRecorridoService.buscarPorId(idAsignacion);
        if (asignacion == null) {
            throw new IllegalArgumentException(
                    "La asignación con id " + idAsignacion + " no existe.");
        }

        // 1. Validar que no exista otra asignación con el mismo recorrido + funcionario
        asignacionRecorridoService
                .listarPorRecorrido(request.getIdRecorrido())
                .stream()
                .filter(a -> a.getIdFuncionario().equals(request.getIdFuncionario())
                        && !a.getIdAsignacionRecorrido().equals(idAsignacion))
                .findFirst()
                .ifPresent(a -> {
                    throw new AsignacionRecorridoAlreadyExistsException(
                            "Ya existe una asignación de este funcionario al recorrido seleccionado.");
                });

        // 2. Recuperar recorrido nuevo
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
        if (estadoCalculado.compareTo(ESTADO_ACTIVO) != 0
                && estadoCalculado.compareTo(ESTADO_AGENDADO) != 0) {
            throw new IllegalStateException(
                    "Solo se pueden asignar funcionarios a recorridos activos o agendados.");
        }

        // 3. Validar unidad del recorrido (debe estar activa)
        UnidadAtencion unidad = unidadService.buscarPorId(recorrido.getIdUnidadAtencion());
        if (unidad == null) {
            throw new IllegalArgumentException(
                    "La unidad de atención del recorrido no existe.");
        }
        if (unidad.getEstado() == null || unidad.getEstado().compareTo(ESTADO_ACTIVO) != 0) {
            throw new IllegalStateException(
                    "Solo se pueden asignar funcionarios a recorridos de unidades activas.");
        }

        // 4. Consultar funcionario en Paramétricas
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

        // 4.1 Validar estado del funcionario (debe estar activo)
        if (funcionario.getEstado() == null
                || funcionario.getEstado().compareTo(ESTADO_ACTIVO) != 0) {
            throw new IllegalStateException(
                    "Solo se pueden asignar funcionarios que se encuentren activos.");
        }

        // No validamos unidad del funcionario (puede ir a cualquier recorrido)

        // 4.2 Validar que el funcionario no tenga otras asignaciones activas/agendadas
        List<AsignacionRecorrido> asignacionesFuncionario =
                asignacionRecorridoService.listarPorFuncionario(request.getIdFuncionario());

        for (AsignacionRecorrido a : asignacionesFuncionario) {
            if (a.getIdAsignacionRecorrido().equals(idAsignacion)) {
                continue; // es la misma asignación que estamos editando
            }

            // solo consideramos asignaciones activas
            if (a.getEstado() == null || a.getEstado().compareTo(ESTADO_ACTIVO) != 0) {
                continue;
            }

            Recorrido otroRecorrido = recorridoService.buscarPorId(a.getIdRecorrido());
            if (otroRecorrido == null || otroRecorrido.getEstado() == null) {
                continue;
            }

            BigDecimal estadoOtro = otroRecorrido.getEstado();
            if (estadoOtro.compareTo(ESTADO_ACTIVO) == 0
                    || estadoOtro.compareTo(ESTADO_AGENDADO) == 0) {
                throw new IllegalStateException(
                        "El funcionario ya se encuentra asignado a otro recorrido activo o agendado.");
            }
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
            // no rompemos el flujo si falla el catálogo; solo dejamos el texto nulo
        }

        // 6. Actualizar la asignación
        asignacion.setIdRecorrido(recorrido.getIdRecorrido());
        asignacion.setIdFuncionario(request.getIdFuncionario());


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

        // por ahora númeroDocumento queda vacío
        response.setNumeroDocumento(null);

        return response;
    }
}
