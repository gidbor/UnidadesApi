package com.unidadesApi.sic.web.unidad;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unidadesApi.sic.application.unidad.dto.request.CrearUnidadRequest;
import com.unidadesApi.sic.application.unidad.dto.response.UnidadResponse;
import com.unidadesApi.sic.application.unidad.usecase.ActualizarUnidadUseCase;
import com.unidadesApi.sic.application.unidad.usecase.CrearUnidadUseCase;
import com.unidadesApi.sic.application.unidad.usecase.ListarUnidadesActivasUseCase;
import com.unidadesApi.sic.application.unidad.usecase.ListarUnidadesUseCase;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/unidades")
@RequiredArgsConstructor
public class UnidadController {

    private final CrearUnidadUseCase crearUnidadUseCase;
    private final ListarUnidadesUseCase listarUnidadesUseCase;
    private final ListarUnidadesActivasUseCase listarUnidadesActivasUseCase;
    private final ActualizarUnidadUseCase actualizarUnidadUseCase;

    @Operation(
        summary = "Crear unidad de atención",
        description = "Crea una nueva unidad de atención con los datos de tipo de unidad, ubicación y coordinador."
    )
    @PostMapping(value = "/guardar", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UnidadResponse> crearUnidad(@Valid @RequestBody CrearUnidadRequest request) {

        UnidadResponse response = crearUnidadUseCase.ejecutar(request);
        // 201 Created porque es un recurso nuevo
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
        summary = "Listar unidades de atención",
        description = "Lista unidades de atención."
    )

    @GetMapping("/listar")
    public ResponseEntity<List<UnidadResponse>> listarUnidades(
        @RequestParam(name = "idTipoUnidad", required = false) Long idTipoUnidad) {
        List<UnidadResponse> unidades = listarUnidadesUseCase.ejecutar(idTipoUnidad);
        return ResponseEntity.ok(unidades);
    }

    /**
     * Ejemplos:
     *  - GET /api/unidades/activas
     *  - GET /api/unidades/activas?idTipoUnidad=3
     */
    
    @GetMapping("/activas")
    public ResponseEntity<List<UnidadResponse>> listarUnidadesActivas(
        @RequestParam(name = "idTipoUnidad", required = false) Long idTipoUnidad) {
        List<UnidadResponse> unidadesActivas = listarUnidadesActivasUseCase.ejecutar(idTipoUnidad);
        return ResponseEntity.ok(unidadesActivas);
    }

     /**
     * Actualizar una unidad de atención existente.
     * Ejemplo:
     *  PUT /api/unidades/actualizar/5
     */
    @PutMapping("/actualizar/{idUnidadAtencion}")
    public ResponseEntity<UnidadResponse> actualizarUnidad(
            @PathVariable Long idUnidadAtencion,
            @Valid @RequestBody CrearUnidadRequest request) {

        UnidadResponse response = actualizarUnidadUseCase.ejecutar(idUnidadAtencion, request);
        return ResponseEntity.ok(response);
    }

}
