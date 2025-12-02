package com.unidadesApi.sic.infrastructure.asignacion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;

public interface AsignacionRecorridoRepository extends JpaRepository<AsignacionRecorrido, Long> {

    List<AsignacionRecorrido> findByIdRecorrido(Long idRecorrido);
    Optional<AsignacionRecorrido> findByIdRecorridoAndIdFuncionario(Long idRecorrido, Long idFuncionario);
    List<AsignacionRecorrido> findByIdFuncionario(Long idFuncionario);
}

