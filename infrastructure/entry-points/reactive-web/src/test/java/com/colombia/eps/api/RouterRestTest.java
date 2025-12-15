package com.colombia.eps.api;

import com.colombia.eps.api.config.TestConfig;
import com.colombia.eps.api.helper.Constants;
import com.colombia.eps.api.helper.CryptoUtil;
import com.colombia.eps.api.helper.ReactiveValidator;
import com.colombia.eps.api.mapper.ProcedureMapper;
import com.colombia.eps.exceptions.PatientWithOutProceduresException;
import com.colombia.eps.usecase.procedure.ProcedureUseCase;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RouterRestTest {

    private WebTestClient webTestClient;

    @Mock
    private ProcedureUseCase procedureUseCase;

    @Mock
    private ProcedureMapper mapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        Mockito.when(mapper.toPatientProcedureResponseList(anyList()))
                .thenReturn(new ArrayList<>());
        Validator validator = TestConfig.configureValidator();
        ReactiveValidator reactiveValidator = new ReactiveValidator(validator);
        Handler handler = new Handler(procedureUseCase, mapper, reactiveValidator);
        RouterRest routerRest = new RouterRest();
        RouterFunction<ServerResponse> routes = routerRest.routerFunction(handler);

        webTestClient = WebTestClient.bindToRouterFunction(routes).build();
    }

    @Test
    void testListenGETUseCase() {
        // Datos de prueba
        int patientId = 123;
        String encryptedPatientId = CryptoUtil.encrypt(String.valueOf(patientId));
        // Configurar el mock del useCase para que retorne un error (como esperas en tu test)
        Mockito.when(procedureUseCase.getProcedureByPatientForFront(patientId))
                .thenReturn(Flux.error(new PatientWithOutProceduresException()));

        // Ejecutar el test
        webTestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(Constants.ENDPOINT_GET_PROCEDURES_BY_PATIENT_FOR_FRONT)
                        .queryParam(Constants.PATIENT, encryptedPatientId)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();

        // Verificar que se llamó al useCase con los parámetros correctos
        verify(procedureUseCase, times(1))
                .getProcedureByPatientForFront(patientId);

    }
}