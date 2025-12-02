package com.unidadesApi.sic.application.asignacion.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.Data;

@Data
public class AsignacionRecorridoResponse {

    private Long idAsignacionRecorrido;

    private Long idRecorrido;
    private Long idFuncionario;

    // Campos de negocio para la tabla
    private String destinoUnidadAtencion; // unidad + país + dpto + ciudad (concatenado)
    private String numeroDocumento;       // por ahora vacío
    private String funcionario;           // nombre del funcionario
    private String cargoFuncionario;
    private BigDecimal estadoUsuario;     // estado del funcionario (tabla funcionarios)
    private BigDecimal estadoRecorrido;   // estado actual del recorrido (0/1/2)
    private BigDecimal estadoAsignacion;  // estado de la asignación (1 activo / 0 inactivo)

    private String nombreUnidadAtencion;
    private String direccionDestino;

    private OffsetDateTime fechaCreacion;
    private OffsetDateTime fechaModificacion;
}
