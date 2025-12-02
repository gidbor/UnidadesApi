package com.unidadesApi.sic.infrastructure.asignacion.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.unidadesApi.sic.domain.asignacion.model.AsignacionRecorrido;
import com.unidadesApi.sic.domain.asignacion.service.AsignacionRecorridoService;
import com.unidadesApi.sic.infrastructure.asignacion.repository.AsignacionRecorridoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AsignacionRecorridoServiceImpl implements AsignacionRecorridoService {

    private final AsignacionRecorridoRepository repository;

    @Override
    public AsignacionRecorrido guardar(AsignacionRecorrido asignacion) {
        return repository.save(asignacion);
    }

    @Override
    public AsignacionRecorrido buscarPorId(Long idAsignacion) {
        return repository.findById(idAsignacion).orElse(null);
    }

    @Override
    public List<AsignacionRecorrido> listarPorRecorrido(Long idRecorrido) {
        return repository.findByIdRecorrido(idRecorrido);
    }

    @Override
    public List<AsignacionRecorrido> listarTodas() {
        return repository.findAll();
    }

    @Override
    public boolean existePorRecorridoYFuncionario(Long idRecorrido, Long idFuncionario) {
        return repository.findByIdRecorridoAndIdFuncionario(idRecorrido, idFuncionario).isPresent();
    }

    @Override
    public List<AsignacionRecorrido> listarPorFuncionario(Long idFuncionario) {
    return repository.findByIdFuncionario(idFuncionario);
}
}
