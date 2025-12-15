package com.colombia.eps.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ProcedureForFront {
    private String name;
    private String doctorId;
    private LocalDateTime date;
    private String observations;
    private String status;
}
