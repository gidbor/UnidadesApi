package com.unidadesApi.sic.infrastructure.recorrido.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unidadesApi.sic.domain.recorrido.model.Recorrido;

public interface RecorridoRepository extends JpaRepository<Recorrido, Long> {

    List<Recorrido> findByIdUnidadAtencion(Long idUnidadAtencion);

    // Buscar por unidad + destino + fechas
    Optional<Recorrido> findByIdUnidadAtencionAndDireccionDestinoAndFechaDestinoInicialAndFechaDestinoFinal(
            Long idUnidadAtencion,
            String direccionDestino,
            OffsetDateTime fechaDestinoInicial,
            OffsetDateTime fechaDestinoFinal
    );
}
