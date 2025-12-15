package com.colombia.eps.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Table("proceduredb")
@ToString
public class ProcedureEntity {
    @Id
    private Long id;
    private String name;
    private int doctorId;
    private LocalDateTime date;
    private int patientId;
    private String observations;
    private String status;
    private Long orderNumber;
    private int cost;
}
