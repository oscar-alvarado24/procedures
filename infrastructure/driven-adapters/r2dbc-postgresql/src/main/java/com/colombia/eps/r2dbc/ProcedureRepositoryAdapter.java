package com.colombia.eps.r2dbc;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.r2dbc.entity.ProcedureEntity;
import com.colombia.eps.r2dbc.helper.ReactiveAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.sql.Timestamp;

@Repository
public class ProcedureRepositoryAdapter extends ReactiveAdapterOperations<Procedure, ProcedureEntity, Long, ProcedureRepository> {
    public ProcedureRepositoryAdapter(ProcedureRepository repository, ObjectMapper mapper) {

        super(repository, mapper, d -> mapper.map(d, Procedure.class));
    }

    public Flux<Procedure> getProcedureByPatient(int patientId) {
        return repository.findByPatientId(patientId)
                .map(this::toModel);
    }

    public Flux<Procedure> getProcedureByDoctors(Flux<Integer> doctorId) {
        return repository.findByDoctorIdIn(doctorId)
                .map(this::toModel);
    }

    public Flux<Procedure> getProcedureBeforeToday(Timestamp timestamp) {
        return repository.findByDateBefore(timestamp)
                .map(this::toModel);
    }

    public Flux<Procedure> getProcedureAfterToday(Timestamp timestamp) {
        return repository.findByDateAfter(timestamp)
                .map(this::toModel);
    }
}