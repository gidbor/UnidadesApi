package com.unidadesApi.sic.application.unidad.dto.feign;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlFuncionarioDTO {

    // Id del funcionario (lo expone Paramétricas)
    private Long idFuncionario;

    private String nombreFuncionario;

    private String cargoFuncionario;

    /**
     * Estado del funcionario (1 = activo, 0 = inactivo).
     * En Paramétricas es BigDecimal(10,2)
     */
    private BigDecimal estado;

    /**
     * Id de la unidad de atención a la que pertenece el funcionario.
     */
    private Long unidadAtencion;
}
