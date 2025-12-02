package com.unidadesApi.sic.application.asignacion.dto.response;

import java.math.BigDecimal;
import lombok.Data;

/**
 * DTO sencillo para poblar el combo de funcionarios en el front.
 */
@Data
public class FuncionarioAsignableResponse {

    private Long idFuncionario;
    private String nombreFuncionario;
    private String cargoFuncionario;
    private BigDecimal estado; // 1 = activo, 0 = inactivo (según Paramétricas)
}
