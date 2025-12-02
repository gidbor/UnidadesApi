package com.unidadesApi.sic.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import lombok.Getter;

@ResponseStatus(HttpStatus.CONFLICT) // 409
@Getter
public class RecorridoAlreadyExistsException extends RuntimeException {

    private final Long idRecorridoExistente;

    public RecorridoAlreadyExistsException(Long idRecorridoExistente, String message) {
        super(message);
        this.idRecorridoExistente = idRecorridoExistente;
    }
}
