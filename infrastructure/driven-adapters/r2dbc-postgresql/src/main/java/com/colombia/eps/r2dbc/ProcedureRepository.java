package com.colombia.eps.r2dbc;

import com.colombia.eps.r2dbc.entity.ProcedureEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.sql.Timestamp;
import java.util.Optional;

public interface ProcedureRepository extends ReactiveCrudRepository<ProcedureEntity, Long>, ReactiveQueryByExampleExecutor<ProcedureEntity> {
    Flux<ProcedureEntity> findByPatientId(int patientId);

    Flux<ProcedureEntity> findByDoctorIdIn(Flux<Integer> doctorId);

    @Query("SELECT * FROM procedure WHERE date < :timestamp ORDER BY date DESC LIMIT 3")
    Flux<ProcedureEntity> findByDateBefore(Timestamp timestamp);

    @Query("SELECT * FROM procedure WHERE date > :timestamp ORDER BY date ASC LIMIT 3")
    Flux<ProcedureEntity> findByDateAfter(Timestamp timestamp);
}
