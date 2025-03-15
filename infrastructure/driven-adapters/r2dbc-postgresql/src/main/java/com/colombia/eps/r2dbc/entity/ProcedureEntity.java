package com.colombia.eps.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import java.sql.Timestamp;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ProcedureEntity {
    @Id
    private Long id;
    private String name;
    private int doctorId;
    private Timestamp date;
    private int patientId;
    private String observations;
    private String status;
    private Long order;
    private int cost;
}
