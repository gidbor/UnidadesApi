package com.unidadesApi.sic.web.recorrido;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.unidadesApi.sic.application.recorrido.dto.request.CrearRecorridoRequest;
import com.unidadesApi.sic.application.recorrido.dto.response.RecorridoResponse;
import com.unidadesApi.sic.application.recorrido.usecase.ActualizarRecorridoUseCase;
import com.unidadesApi.sic.application.recorrido.usecase.CrearRecorridoUseCase;
import com.unidadesApi.sic.application.recorrido.usecase.ListarRecorridosPorUnidadUseCase;
import com.unidadesApi.sic.application.recorrido.usecase.ListarRecorridosUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recorridos")
@RequiredArgsConstructor
public class RecorridoController {

    private final CrearRecorridoUseCase crearRecorridoUseCase;
    private final ListarRecorridosPorUnidadUseCase listarRecorridosPorUnidadUseCase;
    private final ActualizarRecorridoUseCase actualizarRecorridoUseCase;
    private final ListarRecorridosUseCase listarRecorridosUseCase;

    /**
     * Crear un nuevo recorrido asociado a una unidad de atención.
     * POST /api/recorridos/guardar
     */
    @PostMapping("/guardar")
    public ResponseEntity<RecorridoResponse> crearRecorrido(
            @Valid @RequestBody CrearRecorridoRequest request) {

        RecorridoResponse response = crearRecorridoUseCase.ejecutar(request);
        return ResponseEntity.ok(response);
    }

    /** Lista general de todos los recorridos */
    @GetMapping("/listar")
    public ResponseEntity<List<RecorridoResponse>> listarRecorridos() {
        List<RecorridoResponse> recorridos = listarRecorridosUseCase.ejecutar();
        return ResponseEntity.ok(recorridos);
    }

    /**
     * Listar recorridos de una unidad específica.
     * GET /api/recorridos/unidad/{idUnidadAtencion}
     */
    @GetMapping("/unidad/{idUnidadAtencion}")
    public ResponseEntity<List<RecorridoResponse>> listarPorUnidad(
            @PathVariable Long idUnidadAtencion) {

        List<RecorridoResponse> recorridos =
                listarRecorridosPorUnidadUseCase.ejecutar(idUnidadAtencion);
        return ResponseEntity.ok(recorridos);
    }

    @PutMapping("/actualizar/{idRecorrido}")
    public ResponseEntity<RecorridoResponse> actualizarRecorrido(
            @PathVariable Long idRecorrido,
            @Valid @RequestBody CrearRecorridoRequest request) {

        RecorridoResponse response = actualizarRecorridoUseCase.ejecutar(idRecorrido, request);
        return ResponseEntity.ok(response);
    }
}
