package com.colombia.eps.model.procedure;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
public class Procedure {
    private Long id;
    private String name;
    private int doctorId;
    private LocalDateTime date;
    private int patientId;
    private String observations;
    private Status status;
    private Long orderNumber;
    private int cost;
}
