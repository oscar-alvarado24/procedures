package com.colombia.eps.r2dbc;

import com.colombia.eps.r2dbc.entity.ProcedureEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import reactor.core.publisher.Flux;

import java.sql.Timestamp;
import java.util.List;

public interface ProcedureRepository extends R2dbcRepository<ProcedureEntity, Long>, ReactiveQueryByExampleExecutor<ProcedureEntity> {

    @Query("SELECT * FROM proceduredb WHERE status ='ATTENDED' AND patient_id = :patientId AND date BETWEEN :startDate AND :endDate")
    Flux<ProcedureEntity> getProcedureByPatientIdForMonth(int patientId, Timestamp startDate, Timestamp endDate);

    Flux<ProcedureEntity> findByDoctorIdIn(List<Integer> doctorId);

    @Query("SELECT * FROM proceduredb WHERE patient_id = :patientId AND date < :timestamp ORDER BY date DESC")
    Flux<ProcedureEntity> getProcedureByDateBefore(int patientId, Timestamp timestamp);

    @Query("SELECT * FROM proceduredb WHERE patient_id = :patientId AND date > :timestamp ORDER BY date ASC LIMIT 3")
    Flux<ProcedureEntity> getProcedureByDateAfter(int patientId, Timestamp timestamp);

    @Query("SELECT * FROM proceduredb WHERE patient_id = :patientId AND date < :timestamp ORDER BY date DESC")
    Flux<ProcedureEntity> getProcedureByPatientForHistory(int patientId, Timestamp timestamp);
}
