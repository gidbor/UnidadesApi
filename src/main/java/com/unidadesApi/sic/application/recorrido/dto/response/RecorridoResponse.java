package com.unidadesApi.sic.application.recorrido.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.Data;

@Data
public class RecorridoResponse {

    private Long idRecorrido;

    private Long idUnidadAtencion;
    private String nombreUnidadAtencion;

    private String direccionDestino;

    private Long idPais;
    private Long idDepartamento;
    private Long idCiudad;
    private Long idLocalidad;

    private OffsetDateTime fechaDestinoInicial;
    private OffsetDateTime fechaDestinoFinal;

    /**
     * Estado del recorrido:
     * 1 = Activo
     * 0 = Inactivo
     * 2 = Agendado
     */
    private BigDecimal estado;

    /**
     * ¿El recorrido es nuevo?
     * 'S' = Sí
     * 'N' = No
     */
    private String esRecorridoNuevo;

    private OffsetDateTime fechaCreacion;
    private OffsetDateTime fechaModificacion;
}
