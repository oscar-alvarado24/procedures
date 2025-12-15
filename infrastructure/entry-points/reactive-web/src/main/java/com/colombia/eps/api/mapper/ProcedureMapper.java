package com.colombia.eps.api.mapper;

import com.colombia.eps.api.dto.DayProcedureResponse;
import com.colombia.eps.api.dto.DoctorsProcedureResponse;
import com.colombia.eps.api.dto.ProcedureForFront;
import com.colombia.eps.api.dto.ProcedureDto;
import com.colombia.eps.api.dto.ProcedureRequest;
import com.colombia.eps.api.helper.CryptoUtil;
import com.colombia.eps.model.procedure.Procedure;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.reactivecommons.utils.ObjectMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProcedureMapper {
    private final ObjectMapper mapper;

    public Procedure toProcedure(ProcedureRequest procedureRequest) {

        return mapper.map(procedureRequest, Procedure.class);
    }

    public List<Procedure> toProcedureList(ProcedureDto procedureDto) {
        return procedureDto.getProcedures().stream().map(this::toProcedure).toList();
    }

    @SneakyThrows
    public List<ProcedureForFront> toPatientProcedureResponseList(List<Procedure> procedureList) {
        return procedureList.stream().map(this::toPatientProcedureResponse).toList();
    }

    @SneakyThrows
    public ProcedureForFront toPatientProcedureResponse(Procedure procedure) {
        ProcedureForFront response = mapper.map(procedure, ProcedureForFront.class);
        String doctorId = CryptoUtil.encrypt(String.valueOf(response.getDoctorId()));
        response.setDoctorId(doctorId);
        return response;
    }

    public DayProcedureResponse toDayProcedureResponse(Procedure procedure){
        return mapper.map(procedure, DayProcedureResponse.class);
    }

    public List<DoctorsProcedureResponse> toDoctorsProcedureResponseList(List<Procedure> procedureList) {
        return procedureList.stream().map(this::toDoctorsProcedureResponse).toList();
    }

    public DoctorsProcedureResponse toDoctorsProcedureResponse(Procedure procedure){
        return mapper.map(procedure, DoctorsProcedureResponse.class);
    }
}
