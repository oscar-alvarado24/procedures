package com.colombia.eps.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ProcedureDto {
        @NotNull(message = "procedures list is required")
        @NotEmpty(message = "procedures list cannot be empty")
        @Valid
        List<ProcedureRequest> procedures;
}
