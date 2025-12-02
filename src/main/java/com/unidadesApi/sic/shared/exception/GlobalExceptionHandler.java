package com.unidadesApi.sic.shared.exception;

import java.time.OffsetDateTime;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ===== Helpers =====

    // Versión antigua (3 parámetros): la usan todos los handlers "normales"
    private ApiError buildError(HttpStatus status, String message, String path) {
        return buildError(status, message, path, null);
    }

    // Nueva versión con existingId opcional
    private ApiError buildError(HttpStatus status, String message, String path, Long existingId) {
        return ApiError.builder()
                .timestamp(OffsetDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .existingId(existingId)
                .build();
    }

    // ===== Handlers específicos =====

    @ExceptionHandler(UnidadAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleUnidadAlreadyExists(
            UnidadAlreadyExistsException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.CONFLICT; // 409
        ApiError body = buildError(status, ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(RecorridoAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleRecorridoAlreadyExists(
            RecorridoAlreadyExistsException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.CONFLICT; // 409
        ApiError body = buildError(
                status,
                ex.getMessage(),
                request.getRequestURI(),
                ex.getIdRecorridoExistente() // aquí sí usamos el de 4 parámetros
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(AsignacionRecorridoAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleAsignacionRecorridoAlreadyExists(
        AsignacionRecorridoAlreadyExistsException ex,
        HttpServletRequest request) {

    HttpStatus status = HttpStatus.CONFLICT;
    ApiError body = buildError(
            status,
            ex.getMessage(),
            request.getRequestURI()
    );
    return ResponseEntity.status(status).body(body);
}

    @ExceptionHandler(ParametricaNotFoundException.class)
    public ResponseEntity<ApiError> handleParametricaNotFound(
            ParametricaNotFoundException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST; // 400
        ApiError body = buildError(status, ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        // Por ejemplo, cuando no se encuentra una unidad o recorrido
        HttpStatus status = HttpStatus.NOT_FOUND; // 404
        ApiError body = buildError(status, ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    // Handler genérico
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> handleRuntime(
            RuntimeException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiError body = buildError(status, "Ocurrió un error inesperado.", request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
