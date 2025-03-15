package com.colombia.eps.usecase.procedure;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import com.colombia.eps.model.procedure.gateways.ProcedureRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RequiredArgsConstructor
public class ProcedureUseCase {

    private final ProcedureRepository procedureRepository;

    public Flux<String> createProcedures(Flux<Procedure> procedure) {
        return procedureRepository.saveProcedure(procedure);
    }
    public Mono<String> updateDateInProcedure(LocalDateTime date, Long id) {
        return procedureRepository.updateDateInProcedure(date, id);
    }
    public Flux<Procedure> getProcedureByPatient(int patientId) {
        return procedureRepository.getProcedureByPatient(patientId);
    }
    public Flux<Procedure> getProcedureByDoctors(Flux<Integer> doctorId) {
        return procedureRepository.getProcedureByDoctors(doctorId);
    }
    public Flux<Procedure> getProcedureBeforeToDate() {
        return procedureRepository.getProcedureBeforeToday();
    }
    public Flux<Procedure> getProcedureAfterToDate() {
        return procedureRepository.getProcedureAfterToday();
    }
    public Mono<String> updateStatusInProcedure(Status status, Long id) {
        return procedureRepository.updateStatusInProcedure(status, id);
    }
}
