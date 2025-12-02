package com.unidadesApi.sic.domain.asignacion.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "TR_ASIGNACION_RECORRIDO",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UQ_AR_FUNCIONARIO_RECORRIDO",
            columnNames = { "ID_RECORRIDO", "ID_FUNCIONARIO" }
        )
    }
)
@Getter
@Setter
public class AsignacionRecorrido {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TR_ASIGNACION_RECORRIDO_SEQ")
    @SequenceGenerator(
            name = "TR_ASIGNACION_RECORRIDO_SEQ",
            sequenceName = "TR_ASIGNACION_RECORRIDO_SEQ",
            allocationSize = 1
    )
    @Column(name = "ID_ASIGNACION_RECORRIDO", nullable = false)
    private Long idAsignacionRecorrido;

    @Column(name = "ID_RECORRIDO", nullable = false)
    private Long idRecorrido;

    @Column(name = "ID_FUNCIONARIO", nullable = false)
    private Long idFuncionario;

    /**
     * 1 = Asignación activa
     * 0 = Inactiva
     */
    @Column(name = "ESTADO", nullable = false, precision = 1, scale = 0)
    private BigDecimal estado;

    @CreationTimestamp
    @Column(name = "FECHA_CREACION", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "FECHA_MODIFICACION")
    private OffsetDateTime fechaModificacion;
}
