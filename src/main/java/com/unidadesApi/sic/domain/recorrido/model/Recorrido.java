package com.unidadesApi.sic.domain.recorrido.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "TR_RECORRIDO")
@Getter
@Setter
public class Recorrido {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TR_RECORRIDO_SEQ")
    @SequenceGenerator(
            name = "TR_RECORRIDO_SEQ",
            sequenceName = "TR_RECORRIDO_SEQ",
            allocationSize = 1
    )
    @Column(name = "ID_RECORRIDO", nullable = false)
    private Long idRecorrido;

    @Column(name = "ID_UNIDAD_ATENCION", nullable = false)
    private Long idUnidadAtencion;

    @Column(name = "DIRECCION_DESTINO", nullable = false, length = 300)
    private String direccionDestino;

    @Column(name = "ID_PAIS", nullable = false)
    private Long idPais;

    @Column(name = "ID_DEPARTAMENTO", nullable = false)
    private Long idDepartamento;

    @Column(name = "ID_CIUDAD", nullable = false)
    private Long idCiudad;

    @Column(name = "ID_LOCALIDAD")
    private Long idLocalidad;

    @Column(name = "FECHA_DESTINO_INICIAL", nullable = false)
    private OffsetDateTime fechaDestinoInicial;

    @Column(name = "FECHA_DESTINO_FINAL", nullable = false)
    private OffsetDateTime fechaDestinoFinal;

    /**
     * ESTADO:
     * 1 = Activo
     * 0 = Inactivo
     * 2 = Agendado
     */
    @Column(name = "ESTADO", nullable = false, precision = 1, scale = 0)
    private BigDecimal estado;

    /**
     * ¿El recorrido es nuevo?
     * 'S' = Sí
     * 'N' = No
     */
    @Column(name = "ES_RECORRIDO_NUEVO", nullable = false, length = 1)
    private String esRecorridoNuevo;

    @CreationTimestamp
    @Column(name = "FECHA_CREACION", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "FECHA_MODIFICACION")
    private OffsetDateTime fechaModificacion;
}
