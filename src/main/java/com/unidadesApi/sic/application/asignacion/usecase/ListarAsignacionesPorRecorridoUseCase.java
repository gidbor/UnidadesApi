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
public class ListarAsignacionesPorRecorridoUseCase {

    private final AsignacionRecorridoService asignacionRecorridoService;
    private final AsignacionRecorridoMapper asignacionRecorridoMapper;
    private final RecorridoService recorridoService;
    private final UnidadService unidadService;
    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional(readOnly = true)
    public List<AsignacionRecorridoResponse> ejecutar(Long idRecorrido) {

        List<AsignacionRecorrido> asignaciones =
                asignacionRecorridoService.listarPorRecorrido(idRecorrido);

        if (asignaciones.isEmpty()) {
            return List.of();
        }

        Recorrido recorrido = recorridoService.buscarPorId(idRecorrido);
        UnidadAtencion unidad = recorrido != null
                ? unidadService.buscarPorId(recorrido.getIdUnidadAtencion())
                : null;

        // Construimos el destino una sola vez
        String destinoUnidadAtencion = null;
        if (recorrido != null && unidad != null) {
            try {
                PlPaisDTO pais = parametricasApiFeignClient.getPais(recorrido.getIdPais());
                PlDepartamentoDTO dpto = parametricasApiFeignClient
                        .getDepartamento(recorrido.getIdDepartamento());
                PlCiudadDTO ciudad = parametricasApiFeignClient
                        .getCiudad(recorrido.getIdCiudad());

                destinoUnidadAtencion = String.join(" - ",
                        unidad.getNombreUnidadAtencion(),
                        pais.getNombrePais(),
                        dpto.getNombreDepartamento(),
                        ciudad.getNombreCiudad()
                );
            } catch (FeignException e) {
                // si falla paramétricas dejamos destino en null
            }
        }
        
        Map<Long, PlFuncionarioDTO> cacheFuncionarios = new HashMap<>();
        List<AsignacionRecorridoResponse> resultado = new ArrayList<>();

        for (AsignacionRecorrido asignacion : asignaciones) {

            AsignacionRecorridoResponse dto =
                    asignacionRecorridoMapper.toDto(asignacion);

            // Datos de recorrido / unidad
            if (recorrido != null) {
                dto.setEstadoRecorrido(recorrido.getEstado());
                dto.setDireccionDestino(recorrido.getDireccionDestino());
            }
            if (unidad != null) {
                dto.setNombreUnidadAtencion(unidad.getNombreUnidadAtencion());
            }

            dto.setDestinoUnidadAtencion(destinoUnidadAtencion);

            // Datos del funcionario vía Feign (cacheando por id)
            Long idFuncionario = asignacion.getIdFuncionario();
            PlFuncionarioDTO funcionario = cacheFuncionarios.get(idFuncionario);

            if (funcionario == null) {
                try {
                    funcionario = parametricasApiFeignClient.getFuncionario(idFuncionario);
                    cacheFuncionarios.put(idFuncionario, funcionario);
                } catch (FeignException e) {
                    // Si falla, dejamos los campos de funcionario en null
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
