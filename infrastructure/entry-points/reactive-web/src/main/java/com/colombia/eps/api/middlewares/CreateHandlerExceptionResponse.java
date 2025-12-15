package com.colombia.eps.api.middlewares;

import com.colombia.eps.api.helper.Constants;
import com.colombia.eps.exceptions.GetProcedureByPatientException;
import com.colombia.eps.exceptions.PatientNotFoundException;
import com.colombia.eps.exceptions.ValidationFailedException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import com.colombia.eps.exceptions.PatientWithOutProceduresException;

import java.util.Map;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Component
public class CreateHandlerExceptionResponse {

    public static Mono<ServerResponse> handleException(Throwable ex) {
        ServerResponse.BodyBuilder responseBuilder;
        String message;

        if (ex instanceof PatientNotFoundException) {
            responseBuilder = ServerResponse.status(HttpStatus.NOT_FOUND);
            message = Constants.MSG_PATIENT_NOT_FOUND;
        } else if (ex instanceof PatientWithOutProceduresException) {
            responseBuilder = ServerResponse.status(HttpStatus.NOT_FOUND);
            message = Constants.MSG_PATIENT_WITHOUT_PROCEDURES;
        } else if (ex instanceof GetProcedureByPatientException) {
            responseBuilder = ServerResponse.status(HttpStatus.CONFLICT);
            message = Constants.MSG_GET_PROCEDURE_BY_PATIENT_FAILED;
        } else if (ex instanceof ValidationFailedException) {
            responseBuilder = ServerResponse.status(HttpStatus.BAD_REQUEST);
            message = String.format(Constants.MSG_VALIDATION_FAILED,ex.getMessage());
        } else {
            log.error(Constants.LOG_ERROR_OBTAIN, ex);
            responseBuilder = ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR);
            message = Constants.MSG_INTERNAL_SERVER_ERROR;
        }
        return responseBuilder
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(Constants.MESSAGE, message));
    }
}
