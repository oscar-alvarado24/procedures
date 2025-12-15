package com.colombia.eps.api.dto;

import com.colombia.eps.api.helper.ValidEnumValue;
import com.colombia.eps.model.procedure.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class ProcedureRequest {
    @NotNull(message = "name is required")
    private String name;
    @NotNull(message = "doctorId is required")
    @Min(value = 1111111, message = "doctorId must be more than 6 digits")
    private int doctorId;
    @NotNull(message = "date is required")
    private LocalDateTime date;
    @NotNull(message = "doctorId is required")
    @Min(value = 1111111, message = "doctorId must be more than 6 digits")
    private int patientId;
    private String observations;
    @NotNull(message = "status is required")
    @ValidEnumValue(enumClass = Status.class)
    private String status;
    @NotNull(message = "orderNumber is required")
    @Min(value = 0, message = "orderNumber must be more than 1")
    private Long orderNumber;
    @NotNull(message = "cost is required")
    @Min(value = 49, message = "cost must be more than 50 pesos")
    private int cost;
}
