package com.unidadesApi.sic.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // 400
public class ParametricaNotFoundException extends RuntimeException {

    public ParametricaNotFoundException(String message) {
        super(message);
    }
}
