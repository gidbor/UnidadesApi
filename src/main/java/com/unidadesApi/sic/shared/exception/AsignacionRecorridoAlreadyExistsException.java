package com.unidadesApi.sic.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 409
public class AsignacionRecorridoAlreadyExistsException extends RuntimeException {

    public AsignacionRecorridoAlreadyExistsException(String message) {
        super(message);
    }
}
