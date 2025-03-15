package com.colombia.eps.r2dbc.gateway;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import com.colombia.eps.model.procedure.gateways.ProcedureRepository;
import com.colombia.eps.r2dbc.ProcedureRepositoryAdapter;
import com.colombia.eps.r2dbc.exception.DoctorsWithOutProceduresException;
import com.colombia.eps.r2dbc.exception.GetProcedureBeforeTodayFailedException;
import com.colombia.eps.r2dbc.exception.GetProcedureByDoctorsFailedException;
import com.colombia.eps.r2dbc.exception.GetProcedureByPatientFailedException;
import com.colombia.eps.r2dbc.exception.PatientWithOutProceduresException;
import com.colombia.eps.r2dbc.exception.ProcedureNotFoundException;
import com.colombia.eps.r2dbc.exception.ProcedureNotFoundForDateException;
import com.colombia.eps.r2dbc.exception.SaveForUpdateProcedureFailedException;
import com.colombia.eps.r2dbc.exception.SaveProcedureFailedException;
import com.colombia.eps.r2dbc.exception.UpdateDateInProcedureFailedException;
import com.colombia.eps.r2dbc.exception.UpdateStatusInProcedureFailedException;
import com.colombia.eps.r2dbc.helper.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@RequiredArgsConstructor
@Slf4j
public class ProcedureGatewayImpl implements ProcedureRepository {
    private final ProcedureRepositoryAdapter procedureRepositoryAdapter;
    private final TransactionalOperator transactionalOperator;

    /**
     * @param procedure to save
     * @return confirmation message of successfully saved procedure
     */
    @Override
    @Transactional
    public Flux<String> saveProcedure(Flux<Procedure> procedure) {
        return procedureRepositoryAdapter.saveProcedures(procedure).map(procedureSaved -> String.format(Constants.PROCEDURE_SAVED, procedureSaved.getName())).onErrorResume(ex -> {
            log.error(ex.getMessage());
            return Mono.error(new SaveProcedureFailedException());
        });
    }

    /**
     * @param patientId to get procedures
     * @return list of patient procedures
     */
    @Override
    public Flux<Procedure> getProcedureByPatient(int patientId) {
        return procedureRepositoryAdapter.getProcedureByPatient(patientId).switchIfEmpty(Flux.error(new PatientWithOutProceduresException())).onErrorResume(ex -> {
            if (ex instanceof PatientWithOutProceduresException) {
                return Mono.error(ex);
            } else {
                log.error(ex.getMessage());
                return Mono.error(new GetProcedureByPatientFailedException());
            }
        });
    }

    /**
     * @param doctorsId to get procedures
     * @return list of doctors procedures
     */
    @Override
    public Flux<Procedure> getProcedureByDoctors(Flux<Integer> doctorsId) {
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
     * @return list of procedures before today
     */
    @Override
    public Flux<Procedure> getProcedureBeforeToday() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        return procedureRepositoryAdapter.getProcedureBeforeToday(timestamp).switchIfEmpty(Flux.error(new ProcedureNotFoundForDateException())).onErrorResume(ex -> {
            if (ex instanceof ProcedureNotFoundForDateException) {
                return Mono.error(ex);
            } else {
                log.error(ex.getMessage());
                return Mono.error(new GetProcedureBeforeTodayFailedException());
            }
        });
    }

    /**
     * @return list of procedures after today
     */
    @Override
    public Flux<Procedure> getProcedureAfterToday() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        return procedureRepositoryAdapter.getProcedureAfterToday(timestamp);
    }

    /**
     * @param date to update
     * @param id   of procedure to update
     * @return confirmation message of successfully updated procedure
     */
    @Override
    public Mono<String> updateDateInProcedure(LocalDateTime date, Long id) {
        return procedureRepositoryAdapter.getProcedureById(id).switchIfEmpty(Mono.error(new ProcedureNotFoundException())).flatMap(procedureFound -> {
            procedureFound.setDate(Timestamp.valueOf(date));
            return procedureRepositoryAdapter.saveProcedure(procedureFound).map(p -> String.format(Constants.PROCEDURE_UPDATE_SUCCESFULLY, procedureFound.getName(), Constants.UPDATE_DATE)).onErrorResume(ex -> {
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