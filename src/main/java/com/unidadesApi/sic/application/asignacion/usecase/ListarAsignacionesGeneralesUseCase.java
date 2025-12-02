package com.unidadesApi.sic.application.asignacion.usecase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.asignacion.dto.response.AsignacionRecorridoResponse;
import com.unidadesApi.sic.application.asignacion.mapper.AsignacionRecorridoMapper;
import com.unidadesApi.sic.application.unidad.dto.feign.PlCiudadDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlDepartamentoDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlFuncionarioDTO;
import com.unidadesApi.sic.application.unidad.dto.feign.PlPaisDTO;
import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;
import com.unidadesApi.sic.domain.asignacion.service.AsignacionRecorridoService;
import com.unidadesApi.sic.domain.recorrido.model.Recorrido;
import com.unidadesApi.sic.domain.recorrido.service.RecorridoService;
import com.unidadesApi.sic.domain.unidad.model.UnidadAtencion;
import com.unidadesApi.sic.domain.unidad.service.UnidadService;
import com.unidadesApi.sic.infrastructure.unidad.feignClient.ParametricasApiFeignClient;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListarAsignacionesGeneralesUseCase {

    private final AsignacionRecorridoService asignacionRecorridoService;
    private final AsignacionRecorridoMapper asignacionRecorridoMapper;
    private final RecorridoService recorridoService;
    private final UnidadService unidadService;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional(readOnly = true)
    public List<AsignacionRecorridoResponse> ejecutar() {

        List<AsignacionRecorrido> asignaciones = asignacionRecorridoService.listarTodas();
        if (asignaciones.isEmpty()) {
            return List.of();
        }

        Map<Long, Recorrido> cacheRecorridos = new HashMap<>();
        Map<Long, UnidadAtencion> cacheUnidades = new HashMap<>();
        Map<Long, PlFuncionarioDTO> cacheFuncionarios = new HashMap<>();

        // caches de catálogos
        Map<Long, PlPaisDTO> cachePaises = new HashMap<>();
        Map<Long, PlDepartamentoDTO> cacheDepartamentos = new HashMap<>();
        Map<Long, PlCiudadDTO> cacheCiudades = new HashMap<>();

        List<AsignacionRecorridoResponse> resultado = new ArrayList<>();

        for (AsignacionRecorrido asignacion : asignaciones) {

            AsignacionRecorridoResponse dto =
                    asignacionRecorridoMapper.toDto(asignacion);

            // Recorrido
            Recorrido recorrido = cacheRecorridos.computeIfAbsent(
                    asignacion.getIdRecorrido(),
                    recorridoService::buscarPorId
            );

            UnidadAtencion unidad = null;
            if (recorrido != null) {
                dto.setEstadoRecorrido(recorrido.getEstado());
                dto.setDireccionDestino(recorrido.getDireccionDestino());

                unidad = cacheUnidades.computeIfAbsent(
                        recorrido.getIdUnidadAtencion(),
                        unidadService::buscarPorId
                );
            }

            if (unidad != null) {
                dto.setNombreUnidadAtencion(unidad.getNombreUnidadAtencion());
            }

            // destinoUnidadAtencion: unidad + país + dpto + ciudad
            String destinoUnidadAtencion = null;
            if (recorrido != null && unidad != null) {
                try {
                    PlPaisDTO pais = cachePaises.computeIfAbsent(
                            recorrido.getIdPais(),
                            id -> parametricasApiFeignClient.getPais(id)
                    );
                    PlDepartamentoDTO dpto = cacheDepartamentos.computeIfAbsent(
                            recorrido.getIdDepartamento(),
                            id -> parametricasApiFeignClient.getDepartamento(id)
                    );
                    PlCiudadDTO ciudad = cacheCiudades.computeIfAbsent(
                            recorrido.getIdCiudad(),
                            id -> parametricasApiFeignClient.getCiudad(id)
                    );

                    destinoUnidadAtencion = String.join(" - ",
                            unidad.getNombreUnidadAtencion(),
                            pais.getNombrePais(),
                            dpto.getNombreDepartamento(),
                            ciudad.getNombreCiudad()
                    );
                } catch (FeignException e) {
                    // si algo falla en catálogos, dejamos destino en null
                }
            }
            dto.setDestinoUnidadAtencion(destinoUnidadAtencion);

            // Funcionario vía Paramétricas
            Long idFuncionario = asignacion.getIdFuncionario();
            PlFuncionarioDTO funcionario = cacheFuncionarios.get(idFuncionario);

            if (funcionario == null) {
                try {
                    funcionario = parametricasApiFeignClient.getFuncionario(idFuncionario);
                    cacheFuncionarios.put(idFuncionario, funcionario);
                } catch (FeignException e) {
                    funcionario = null;
                }
            }

            if (funcionario != null) {
                dto.setFuncionario(funcionario.getNombreFuncionario());
                dto.setCargoFuncionario(funcionario.getCargoFuncionario());
                dto.setEstadoUsuario(funcionario.getEstado());
            }

            resultado.add(dto);
        }

        return resultado;
    }
}
