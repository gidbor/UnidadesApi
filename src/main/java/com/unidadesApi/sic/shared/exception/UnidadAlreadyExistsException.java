package com.unidadesApi.sic.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import jakarta.servlet.http.HttpServletRequest;

@ResponseStatus(HttpStatus.CONFLICT)
public class UnidadAlreadyExistsException extends RuntimeException {

    public UnidadAlreadyExistsException(String nombre) {
        super("Ya existe una unidad de atención con el nombre: " + nombre);
    }
}
