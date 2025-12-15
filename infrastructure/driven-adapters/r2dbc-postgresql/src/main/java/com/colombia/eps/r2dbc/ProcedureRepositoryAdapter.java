package com.colombia.eps.r2dbc;

import com.colombia.eps.exceptions.GetProcedureByPatientException;
import com.colombia.eps.exceptions.PatientWithOutProceduresException;
import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.r2dbc.entity.ProcedureEntity;
import com.colombia.eps.r2dbc.helper.GetOptions;
import com.colombia.eps.r2dbc.helper.ReactiveAdapterOperations;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Slf4j
@Repository
public class ProcedureRepositoryAdapter extends ReactiveAdapterOperations<Procedure, ProcedureEntity, Long, ProcedureRepository> {
    public ProcedureRepositoryAdapter(ProcedureRepository repository, ObjectMapper mapper) {

        super(repository, mapper, d -> mapper.map(d, Procedure.class));
    }

    public Flux<Procedure> getProcedureByPatientForFront(int patientId) {
        CompletableFuture<Flux<ProcedureEntity>> pastProcedure = CompletableFuture.supplyAsync(() -> repository.getProcedureByDateBefore(patientId, Timestamp.valueOf(LocalDateTime.now())).take(3L));
        CompletableFuture<Flux<ProcedureEntity>> futureProcedure = CompletableFuture.supplyAsync(() -> repository.getProcedureByDateAfter(patientId, Timestamp.valueOf(LocalDateTime.now())).take(3L));
        return Mono.zip(Mono.fromFuture(pastProcedure), Mono.fromFuture(futureProcedure))
                .flatMapMany(tuple -> Flux.concat(tuple.getT1(), tuple.getT2()))
                .map(this::toModel).switchIfEmpty(Flux.error(new PatientWithOutProceduresException()))
                .onErrorMap(throwable -> {
                    if (throwable instanceof PatientWithOutProceduresException) {
                        return throwable;
                    }
                    log.error("Error combining and transforming procedures", throwable);
                    return new GetProcedureByPatientException();
                });
    }

    public Flux<Procedure> getProcedureByPatientForHistory(int patientId){
        return repository.getProcedureByPatientForHistory(patientId, new Timestamp(System.currentTimeMillis()))
                .take(10L).map(this::toModel)
                .switchIfEmpty(Flux.error(new PatientWithOutProceduresException()));
    }

    public Flux<Procedure> getProcedureByDoctors(List<Integer> doctorId) {
        return repository.findByDoctorIdIn(doctorId).map(this::toModel);
    }

}
