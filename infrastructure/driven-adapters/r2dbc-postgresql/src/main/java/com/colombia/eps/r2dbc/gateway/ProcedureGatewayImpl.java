package com.colombia.eps.r2dbc.gateway;

import com.colombia.eps.exceptions.DoctorsWithOutProceduresException;
import com.colombia.eps.exceptions.GetProcedureAfterTodayFailedException;
import com.colombia.eps.exceptions.GetProcedureBeforeTodayFailedException;
import com.colombia.eps.exceptions.GetProcedureByDoctorsFailedException;
import com.colombia.eps.exceptions.GetProcedureByPatientException;
import com.colombia.eps.exceptions.PatientWithOutProceduresException;
import com.colombia.eps.exceptions.ProcedureNotFoundException;
import com.colombia.eps.exceptions.ProcedureNotFoundForDateException;
import com.colombia.eps.exceptions.SaveForUpdateProcedureFailedException;
import com.colombia.eps.exceptions.SaveProcedureFailedException;
import com.colombia.eps.exceptions.UpdateDateInProcedureFailedException;
import com.colombia.eps.exceptions.UpdateStatusInProcedureFailedException;
import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import com.colombia.eps.model.procedure.gateways.ProcedureRepositoryModel;
import com.colombia.eps.r2dbc.ProcedureRepositoryAdapter;

import com.colombia.eps.r2dbc.helper.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class ProcedureGatewayImpl implements ProcedureRepositoryModel {
    private final ProcedureRepositoryAdapter procedureRepositoryAdapter;

    /**
     * @param procedure to save
     * @return confirmation message of successfully saved procedure
     */
    @Override
    @Transactional
    public Flux<String> saveProcedure(Flux<Procedure> procedure) {
        return procedureRepositoryAdapter.saveProcedures(procedure).map(procedureSaved -> String.format(Constants.PROCEDURE_SAVED, procedureSaved.getName())).onErrorResume(ex -> {
            log.error(ex.getMessage());
            return Mono.error(new SaveProcedureFailedException(ex.getMessage()));
        });
    }

    /**
     * @param patientId to get procedures
     * @return list of patient procedures
     */
    @Override
    public Flux<Procedure> getProcedureByPatientForFront(int patientId) {

        return procedureRepositoryAdapter.getProcedureByPatientForFront(patientId)
                .switchIfEmpty(Flux.error(new PatientWithOutProceduresException()))
                .onErrorResume(ex -> {
                    Throwable error;
                    if (ex instanceof PatientWithOutProceduresException) {
                        error = ex;
                    } else if (ex instanceof GetProcedureByPatientException) {
                        error = ex;
                    } else{
                        String message = String.format(Constants.UNMAPPED_ERROR,ex.getClass().getSimpleName());
                        log.error(message, ex);
                        error=new GetProcedureByPatientException();
                    }
                    return Flux.error(error);
                });
    }

    /**
     * @param patientId to get procedures
     * @return list of patient procedures
     */
    @Override
    public Flux<Procedure> getProcedureByPatientForHistory(int patientId) {

        return procedureRepositoryAdapter.getProcedureByPatientForHistory(patientId)
                .switchIfEmpty(Flux.error(new PatientWithOutProceduresException()))
                .onErrorResume(ex -> {
                    Throwable error;
                    if (ex instanceof PatientWithOutProceduresException) {
                        error = ex;
                    } else if (ex instanceof GetProcedureByPatientException) {
                        error = ex;
                    } else{
                        String message = String.format(Constants.UNMAPPED_ERROR,ex.getClass().getSimpleName());
                        log.error(message, ex);
                        error=new GetProcedureByPatientException();
                    }
                    return Flux.error(error);
                });
    }

    /**
     * @param doctorsId to get procedures
     * @return list of doctors procedures
     */
    @Override
    public Flux<Procedure> getProcedureByDoctors(List<Integer> doctorsId) {
        return procedureRepositoryAdapter.getProcedureByDoctors(doctorsId).switchIfEmpty(Flux.error(new DoctorsWithOutProceduresException())).onErrorResume(ex -> {
            if (ex instanceof DoctorsWithOutProceduresException) {
                return Mono.error(ex);
            } else {
                log.error(ex.getMessage());
                return Mono.error(new GetProcedureByDoctorsFailedException());
            }
        });
    }

    /**
     * @param date to update
     * @param id   of procedure to update
     * @return confirmation message of successfully updated procedure
     */
    @Override
    @Transactional
    public Mono<String> updateDateInProcedure(LocalDateTime date, Long id) {
        return procedureRepositoryAdapter.getProcedureById(id).switchIfEmpty(Mono.error(new ProcedureNotFoundException()))
                .flatMap(procedureFound -> {
                    procedureFound.setDate(date);
                    return procedureRepositoryAdapter.saveProcedure(procedureFound)
                            .map(p -> String.format(Constants.PROCEDURE_UPDATE_SUCCESFULLY, procedureFound.getName(), Constants.UPDATE_DATE))
                            .onErrorResume(ex -> {
                                if (ex instanceof ProcedureNotFoundException) {
                                    return Mono.error(ex);
                                } else {
                                    log.error(ex.getMessage());
                                    return Mono.error(new SaveForUpdateProcedureFailedException());
                                }
                            });
                })
                .onErrorResume(ex -> {
                    if (ex instanceof ProcedureNotFoundException) {
                        return Mono.error(ex);
                    } else if (ex instanceof SaveForUpdateProcedureFailedException) {
                        return Mono.error(ex);
                    } else {
                        log.error(ex.getMessage());
                        return Mono.error(new UpdateDateInProcedureFailedException());
                    }
                });
    }

    /**
     * @param status to update
     * @param id of procedure to update
     * @return confirmation message of successfully updated procedure
     */
    @Override
    @Transactional
    public Mono<String> updateStatusInProcedure(Status status, Long id) {
        return procedureRepositoryAdapter.getProcedureById(id).switchIfEmpty(Mono.error(new ProcedureNotFoundException())).flatMap(procedureFound -> {
            procedureFound.setStatus(status.name());
            return procedureRepositoryAdapter.saveProcedure(procedureFound).map(p -> String.format(Constants.PROCEDURE_UPDATE_SUCCESFULLY, procedureFound.getName(), Constants.UPDATE_STATUS)).onErrorResume(ex -> {
                if (ex instanceof ProcedureNotFoundException) {
                    return Mono.error(ex);
                } else {
                    log.error(ex.getMessage());
                    return Mono.error(new SaveForUpdateProcedureFailedException());
                }
            });
        }).onErrorResume(ex -> {
            if (ex instanceof ProcedureNotFoundException) {
                return Mono.error(ex);
            } else if (ex instanceof SaveForUpdateProcedureFailedException) {
                return Mono.error(ex);
            } else {
                log.error(ex.getMessage());
                return Mono.error(new UpdateStatusInProcedureFailedException());
            }
        });
    }
}