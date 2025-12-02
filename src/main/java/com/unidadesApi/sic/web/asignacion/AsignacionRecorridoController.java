package com.unidadesApi.sic.web.asignacion;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.unidadesApi.sic.application.asignacion.dto.request.CrearAsignacionRecorridoRequest;
import com.unidadesApi.sic.application.asignacion.dto.request.EditarAsignacionRecorridoRequest;
import com.unidadesApi.sic.application.asignacion.dto.response.AsignacionRecorridoResponse;
import com.unidadesApi.sic.application.asignacion.dto.response.FuncionarioAsignableResponse;
import com.unidadesApi.sic.application.asignacion.usecase.CrearAsignacionRecorridoUseCase;
import com.unidadesApi.sic.application.asignacion.usecase.EditarAsignacionRecorridoUseCase;
import com.unidadesApi.sic.application.asignacion.usecase.ListarAsignacionesGeneralesUseCase;
import com.unidadesApi.sic.application.asignacion.usecase.ListarAsignacionesPorRecorridoUseCase;
import com.unidadesApi.sic.application.asignacion.usecase.ListarFuncionariosAsignablesUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/asignaciones")
@RequiredArgsConstructor
public class AsignacionRecorridoController {

    private final CrearAsignacionRecorridoUseCase crearAsignacionRecorridoUseCase;
    private final ListarAsignacionesPorRecorridoUseCase listarAsignacionesPorRecorridoUseCase;
    private final ListarFuncionariosAsignablesUseCase listarFuncionariosAsignablesUseCase;
    private final ListarAsignacionesGeneralesUseCase listarAsignacionesGeneralesUseCase;
    private final EditarAsignacionRecorridoUseCase editarAsignacionRecorridoUseCase;

    @PostMapping("/guardar")
    public ResponseEntity<AsignacionRecorridoResponse> crearAsignacion(
            @Valid @RequestBody CrearAsignacionRecorridoRequest request) {

        AsignacionRecorridoResponse response = crearAsignacionRecorridoUseCase.ejecutar(request);
        return ResponseEntity.ok(response);
    }

    // Listado general
    @GetMapping
    public ResponseEntity<List<AsignacionRecorridoResponse>> listarTodas() {

        List<AsignacionRecorridoResponse> lista = listarAsignacionesGeneralesUseCase.ejecutar();

        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{idAsignacion}")
    public ResponseEntity<AsignacionRecorridoResponse> editarAsignacion(
            @PathVariable Long idAsignacion,
            @Valid @RequestBody EditarAsignacionRecorridoRequest request) {

        AsignacionRecorridoResponse response =
                editarAsignacionRecorridoUseCase.ejecutar(idAsignacion, request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/recorrido/{idRecorrido}")
    public ResponseEntity<List<AsignacionRecorridoResponse>> listarPorRecorrido(
            @PathVariable Long idRecorrido) {

        List<AsignacionRecorridoResponse> lista =
                listarAsignacionesPorRecorridoUseCase.ejecutar(idRecorrido);
        return ResponseEntity.ok(lista);
    }

     /**
     * Listar funcionarios activos para asignar a recorridos.
     * GET /api/asignaciones/funcionarios
     */
    @GetMapping("/funcionarios")
    public ResponseEntity<List<FuncionarioAsignableResponse>> listarFuncionariosAsignables() {

        List<FuncionarioAsignableResponse> lista =
                listarFuncionariosAsignablesUseCase.ejecutar();

        return ResponseEntity.ok(lista);
    }
}
