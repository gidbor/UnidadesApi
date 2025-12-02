package com.unidadesApi.sic.application.recorrido.dto.request;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearRecorridoRequest {

    /** Unidad a la que pertenece el recorrido */
    @NotNull
    private Long idUnidadAtencion;

    /** Dirección del destino del recorrido */
    @NotNull
    @Size(max = 300)
    private String direccionDestino;

    /** Ubicación del destino (igual que unidad de atención) */
    @NotNull
    private Long idPais;

    @NotNull
    private Long idDepartamento;

    @NotNull
    private Long idCiudad;

    private Long idLocalidad;

    /** Fechas del recorrido (fecha/hora) */
    @NotNull
    private OffsetDateTime fechaDestinoInicial;

    @NotNull
    private OffsetDateTime fechaDestinoFinal;

    /**
     * ¿El recorrido es nuevo?
     * true = Sí
     * false = No
     */
    @NotNull
    private Boolean esRecorridoNuevo;

    private BigDecimal estado;
}
