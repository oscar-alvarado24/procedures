package com.colombia.eps.model.procedure.gateways;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface ProcedureRepositoryModel {
    Flux<String> saveProcedure(Flux<Procedure> procedure);
    Flux<Procedure> getProcedureByPatientForFront(int patientId);
    Flux<Procedure> getProcedureByPatientForHistory(int patientId);
    Flux<Procedure> getProcedureByDoctors(List<Integer> doctorId);
    Mono<String> updateDateInProcedure(LocalDateTime date, Long id);
    Mono<String> updateStatusInProcedure(Status status, Long id);
}
