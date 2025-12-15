package com.colombia.eps.api;

import com.colombia.eps.api.helper.Constants;
import com.colombia.eps.api.helper.CryptoUtil;
import com.colombia.eps.api.helper.ReactiveValidator;
import com.colombia.eps.api.middlewares.CreateHandlerExceptionResponse;
import com.colombia.eps.api.dto.ProcedureDto;
import com.colombia.eps.api.mapper.ProcedureMapper;
import com.colombia.eps.exceptions.CryptoException;
import com.colombia.eps.exceptions.ParamMissingException;
import com.colombia.eps.exceptions.PatientIdMissingException;
import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import com.colombia.eps.usecase.procedure.ProcedureUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;


@Component
@RequiredArgsConstructor
@Slf4j
public class Handler {
    private final ProcedureUseCase useCase;
    private final ProcedureMapper mapper;
    private final ReactiveValidator reactiveValidator;

    @PreAuthorize(Constants.ROLE_PATIENT)
    public Mono<ServerResponse> getProcedureByPatientForFrontPresentation(ServerRequest serverRequest) {
        return decryptString(serverRequest, Constants.PATIENT)
                .flatMap(patientId -> useCase.getProcedureByPatientForFront(Integer.parseInt(patientId))
                        .collectList()
                        .flatMap(procedures -> ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(mapper.toPatientProcedureResponseList(procedures))))
                .onErrorResume(CreateHandlerExceptionResponse::handleException);
    }

    @PreAuthorize(Constants.ROLE_PATIENT)
    public Mono<ServerResponse> getProcedureByPatientForHistory(ServerRequest serverRequest) {
        return decryptString(serverRequest, Constants.PATIENT)
                .flatMap(patientId -> useCase.getProcedureByPatientForHistory(Integer.parseInt(patientId))
                        .collectList()
                        .flatMap(procedures -> ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(mapper.toPatientProcedureResponseList(procedures))))
                .onErrorResume(CreateHandlerExceptionResponse::handleException);
    }

    @PreAuthorize(Constants.ROLE_PATIENT_OR_DOCTOR)
    public Mono<ServerResponse> saveProcedures(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(ProcedureDto.class)
                .flatMap(reactiveValidator::validate)
                .flatMap(procedures -> {
                    List<Procedure> proceduresSave = mapper.toProcedureList(procedures);
                    return useCase.createProcedures(Flux.fromIterable(proceduresSave))
                            .collectList()
                            .flatMap(proceduresSaved -> ServerResponse.ok()
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .bodyValue(proceduresSaved));
                })
                .onErrorResume(CreateHandlerExceptionResponse::handleException);
    }

    public Mono<ServerResponse> getProceduresByDoctors(ServerRequest serverRequest) {
        String doctorIdsString = serverRequest.pathVariable(Constants.DOCTOR_IDS);

        List<Integer> doctorIds = Arrays.stream(doctorIdsString.split(","))
                .map(Integer::parseInt)
                .toList();

        return useCase.getProceduresByDoctors(doctorIds)
                .collectList()
                .flatMap(procedures -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(mapper.toDoctorsProcedureResponseList(procedures)))
                .onErrorResume(CreateHandlerExceptionResponse::handleException);
    }

    public Mono<ServerResponse> updateDateInProcedure(ServerRequest serverRequest) {
        Long id = Long.parseLong(serverRequest.pathVariable(Constants.ID));
        String dateString = serverRequest.pathVariable(Constants.DATE);
        LocalDateTime date = LocalDateTime.parse(dateString);

        return useCase.updateDateInProcedure(date,id)
                .flatMap(procedureUpdated -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(procedureUpdated))
                .onErrorResume(CreateHandlerExceptionResponse::handleException);
    }

    public Mono<ServerResponse> updateStatusInProcedure(ServerRequest serverRequest) {
        Long id = Long.parseLong(serverRequest.pathVariable(Constants.ID));
        String statusString = serverRequest.pathVariable(Constants.STATUS);
        Status status = Status.valueOf(statusString);

        return useCase.updateStatusInProcedure(status, id)
                .flatMap(procedureUpdated -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(procedureUpdated))
                .onErrorResume(CreateHandlerExceptionResponse::handleException);
    }

    private Mono<String> decryptString(ServerRequest request, String parameter) {
        String parameterReceived = request.queryParam(parameter).orElse("");
        String decodeResult = URLDecoder.decode(parameterReceived, StandardCharsets.UTF_8);
        Optional<String> parameterValue = decodeResult.isEmpty() ? Optional.empty() : Optional.of(decodeResult);
        return CryptoUtil.decryptMethod( parameterValue.orElseThrow(()->new ParamMissingException(String.format(Constants.MSG_ERROR_PARAM_MISSING,parameter))))
                .onErrorMap(e -> new CryptoException(e.getMessage(), (Exception) e));
    }
}
