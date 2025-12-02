package com.unidadesApi.sic.application.asignacion.usecase;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unidadesApi.sic.application.asignacion.dto.response.FuncionarioAsignableResponse;
import com.unidadesApi.sic.application.unidad.dto.feign.PlFuncionarioDTO;
import com.unidadesApi.sic.infrastructure.unidad.feignClient.ParametricasApiFeignClient;
import com.unidadesApi.sic.shared.exception.ParametricaNotFoundException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListarFuncionariosAsignablesUseCase {

    private static final BigDecimal ESTADO_ACTIVO = BigDecimal.ONE;

    private final ParametricasApiFeignClient parametricasApiFeignClient;

    @Transactional(readOnly = true)
    public List<FuncionarioAsignableResponse> ejecutar() {

        List<PlFuncionarioDTO> funcionarios;
        try {
            funcionarios = parametricasApiFeignClient.getFuncionarios();
        } catch (FeignException e) {
            throw new ParametricaNotFoundException(
                    "Error al consultar los funcionarios en Paramétricas: " + e.getMessage());
        }

        // Filtramos solo activos y mapeamos al DTO del front
        return funcionarios.stream()
                .filter(f -> f.getEstado() != null
                        && ESTADO_ACTIVO.compareTo(f.getEstado()) == 0)
                .map(f -> {
                    FuncionarioAsignableResponse dto = new FuncionarioAsignableResponse();
                    dto.setIdFuncionario(f.getIdFuncionario());
                    dto.setNombreFuncionario(f.getNombreFuncionario());
                    dto.setCargoFuncionario(f.getCargoFuncionario());
                    dto.setEstado(f.getEstado());
                    return dto;
                })
                .toList();
    }
}
