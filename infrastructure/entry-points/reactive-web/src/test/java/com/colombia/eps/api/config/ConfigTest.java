package com.colombia.eps.api.config;

import com.colombia.eps.api.Handler;
import com.colombia.eps.api.RouterRest;
import com.colombia.eps.api.helper.Constants;
import com.colombia.eps.api.helper.CryptoUtil;
import com.colombia.eps.api.helper.ReactiveValidator;
import com.colombia.eps.api.mapper.ProcedureMapper;
import com.colombia.eps.usecase.procedure.ProcedureUseCase;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@ContextConfiguration(classes = {RouterRest.class, Handler.class, SecurityHeadersConfig.class})
@WebFluxTest
@Import({CorsConfig.class, TestConfig.class})
class ConfigTest {

    @Autowired
    private WebTestClient webTestClient;
    @Autowired
    private SecurityHeadersConfig securityHeadersConfig;
    @Mock
    private ProcedureUseCase procedureUseCase;
    @Mock
    private ProcedureMapper mapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        Validator validator = TestConfig.configureValidator();
        ReactiveValidator reactiveValidator = new ReactiveValidator(validator);
        Handler handler = new Handler(procedureUseCase, mapper, reactiveValidator);
        RouterRest routerRest = new RouterRest();
        RouterFunction<ServerResponse> routes = routerRest.routerFunction(handler);

        webTestClient = WebTestClient.bindToRouterFunction(routes).webFilter(securityHeadersConfig).configureClient().build();
    }

    @Test
    void corsConfigurationShouldAllowOrigins() {
        int patientId = 123;
        String encryptedPatientId = CryptoUtil.encrypt(String.valueOf(patientId));

        Mockito.when(procedureUseCase.getProcedureByPatientForHistory(patientId)).thenReturn(Flux.empty());
        webTestClient.mutateWith(SecurityMockServerConfigurers.mockJwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_pacientes"))))
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(Constants.ENDPOINT_GET_PROCEDURES_BY_PATIENT_FOR_HISTORY)
                        .queryParam(Constants.PATIENT, encryptedPatientId)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Content-Security-Policy", "default-src 'self'; frame-ancestors 'self'; form-action 'self'")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000;")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin");
    }


}