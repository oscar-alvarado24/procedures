package com.colombia.eps.model.procedure.gateways;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface ProcedureRepository {
    Flux<String> saveProcedure(Flux<Procedure> procedure);
    Flux<Procedure> getProcedureByPatient(int patientId);
    Flux<Procedure> getProcedureByDoctors(Flux<Integer> doctorId);
    Flux<Procedure> getProcedureBeforeToday();
    Flux<Procedure> getProcedureAfterToday();
    Mono<String> updateDateInProcedure(LocalDateTime date, Long id);
    Mono<String> updateStatusInProcedure(Status status, Long id);
}
