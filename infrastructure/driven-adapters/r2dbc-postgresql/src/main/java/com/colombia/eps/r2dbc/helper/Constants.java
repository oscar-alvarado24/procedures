package com.colombia.eps.r2dbc.helper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {
    public static final String PROCEDURE_SAVED = "Se a guardado el procedimiento: %s con exito";
    public static final String ERROR_SAVE_PROCEDURE = "Error al guardar el procedimiento: %s";
    public static final String PROCEDURE_UPDATE_SUCCESFULLY = "Procedimiento %s se le actualizó %s correctamente";
    public static final String UPDATE_DATE = "la fecha";
    public static final String UPDATE_STATUS = "el estado";
    public static final String LOG_ERROR_GET_PROCEDURE_BY_PATIENT = "Se produjo un error al consultar los procedimientos por paciente: ";
    public static final String LOG_PATIENT_WITHOUT_PROCEDURES = "Paciente sin procedimientos asignados";
    public static final String UNMAPPED_ERROR = "Error de tipo: %s";
}


