package com.colombia.eps.api.helper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {
    public static final String MSG_INTERNAL_SERVER_ERROR = "Ocurrio un error interno, intenta mas tarde";
    public static final String ENDPOINT_GET_PROCEDURES_BY_PATIENT_FOR_FRONT = "/api/procedure/get-procedure-by-patient/front-version";
    public static final String ENDPOINT_GET_PROCEDURES_BY_PATIENT_FOR_HISTORY = "/api/procedure/get-procedure-by-patient/history-version";
    public static final String PROFILE_TEST = "test";
    public static final String MSG_PATIENT_NOT_FOUND = "Paciente no encontrado";
    public static final String MSG_PATIENT_WITHOUT_PROCEDURES = "El paciente no cuenta con procedimientos creados";
    public static final String PATIENT = "patient";
    public static final String ROLE_PATIENT = "hasRole('PACIENTES')";
    public static final String MSG_GET_PROCEDURE_BY_PATIENT_FAILED = "Error interno, por favor intenta mas tarde";
    public static final String LOG_ERROR_OBTAIN = "Error obtenido: ";
    public static final String MESSAGE = "message";
    public static final String ENDPOINT_SAVE_PROCEDURES = "/api/procedure/save";
    public static final String ROLE_PATIENT_OR_DOCTOR = "hasAnyRole('ADMIN', 'PACIENTES')";
    public static final String ENDPOINT_GET_PROCEDURES_BEFORE_TODAY = "/api/procedure/get-procedure-before-today/{patientId}";
    public static final String ENDPOINT_GET_PROCEDURES_AFTER_TODAY = "/api/procedure/get-procedure-after-today/{patientId}";
    public static final String ENDPOINT_GET_PROCEDURES_BY_DOCTORS = "/api/procedure/get-procedure-by-doctors/{doctorIds}";
    public static final String DOCTOR_IDS = "doctorIds";
    public static final String ENDPOINT_UPDATE_DATE_IN_PROCEDURE = "/api/procedure/update-date/{date}/{id}";
    public static final String ID = "id";
    public static final String DATE = "date";
    public static final String ENDPOINT_UPDATE_STATUS_IN_PROCEDURE = "/api/procedure/update-status/{status}/{id}";
    public static final String STATUS = "status";
    public static final String REQUEST_TYPE = "request-type";
    public static final String EMPTY = "";
    public static final String LIMIT = "limit";
    public static final String DEFAULT_LIMIT = "0";
    public static final String ALGORITHM = "AES/GCM/NoPadding";
    public static final String CHARSET_NAME = "UTF-8";
    public static final String MSG_PATIENT_ID_MISSING = "El parametro patientId es obligatorio";
    public static final String MSG_ERROR_PARAM_MISSING = "Parameter %s is mandatory";
    public static final String MSG_VALIDATION_FAILED = "Presentas los siguientes errores en la peticion: %s";
}