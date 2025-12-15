package com.colombia.eps.usecase.procedure;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.model.procedure.Status;
import com.colombia.eps.model.procedure.gateways.ProcedureRepositoryModel;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class ProcedureUseCase {
    private final ProcedureRepositoryModel procedureRepositoryModel;

    public Flux<String> createProcedures(Flux<Procedure> procedure) {
        return procedureRepositoryModel.saveProcedure(procedure);
    }
    public Mono<String> updateDateInProcedure(LocalDateTime date, Long id) {
        return procedureRepositoryModel.updateDateInProcedure(date, id);
    }
    public Flux<Procedure> getProcedureByPatientForFront(int patientId) {
        return procedureRepositoryModel.getProcedureByPatientForFront(patientId)
                .onErrorResume(Flux::error);
    }
    public Flux<Procedure> getProcedureByPatientForHistory(int patientId) {
        return procedureRepositoryModel.getProcedureByPatientForHistory(patientId)
                .onErrorResume(Flux::error);
    }
    public Flux<Procedure> getProceduresByDoctors(List<Integer> doctorId) {
        return procedureRepositoryModel.getProcedureByDoctors(doctorId);
    }
    public Mono<String> updateStatusInProcedure(Status status, Long id) {
        return procedureRepositoryModel.updateStatusInProcedure(status, id);
    }
}
