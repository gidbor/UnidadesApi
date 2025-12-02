package com.unidadesApi.sic.application.asignacion.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EditarAsignacionRecorridoRequest {

    @NotNull
    private Long idRecorrido;

    @NotNull
    private Long idFuncionario;
}
