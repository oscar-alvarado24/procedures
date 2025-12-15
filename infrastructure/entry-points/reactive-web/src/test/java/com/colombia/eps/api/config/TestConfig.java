package com.colombia.eps.api.config;

import com.colombia.eps.api.helper.ReactiveValidator;
import com.colombia.eps.api.mapper.ProcedureMapper;
import com.colombia.eps.model.procedure.gateways.ProcedureRepositoryModel;
import com.colombia.eps.usecase.procedure.ProcedureUseCase;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;

@Configuration
public class TestConfig {
    @Value("${jwt.json-exp-roles}")
    private String jsonExpRoles;

    @Bean
    public WebFilter securityHeadersFilter() {
        return new SecurityHeadersConfig();
    }

    @Bean
    public ProcedureUseCase procedureUseCase() {
        return mock(ProcedureUseCase.class);
    }

    @Bean
    public ProcedureMapper procedureMapper() {
        return mock(ProcedureMapper.class);
    }

    @Bean
    public ProcedureRepositoryModel procedureRepositoryModel() {
        return mock(ProcedureRepositoryModel.class);
    }

    @Bean
    public static Validator configureValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        return factory.getValidator();
    }

    @Bean
    public ReactiveValidator reactiveValidator(Validator validator) {
        return new ReactiveValidator(validator);
    }

    @Bean
    @Primary
    @Profile("test")
    public ReactiveJwtDecoder jwtDecoder() {
        ReactiveJwtDecoder jwtDecoder = mock(ReactiveJwtDecoder.class);

        Jwt jwt = createTestJwtWithRoles(Arrays.asList("pacientes", "USER"));

        Mockito.when(jwtDecoder.decode(anyString())).thenReturn(Mono.just(jwt));
        return jwtDecoder;
    }
    private Jwt createTestJwtWithRoles(java.util.List<String> roles) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("azp", "test-client-id");

        // Crear estructura de claims manualmente en vez de usar conversión
        createNestedClaimsStructure(claims, jsonExpRoles, roles);

        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("iss", "https://cognito-idp.example.com")
                .claims(c -> c.putAll(claims))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }

    private void createNestedClaimsStructure(Map<String, Object> claims, String jsonPath, java.util.List<String> roles) {
        // Elimina los primeros "/" si existen
        String normalizedPath = jsonPath.startsWith("/") ? jsonPath.substring(1) : jsonPath;
        String[] pathSegments = normalizedPath.split("/");

        if (pathSegments.length == 0) {
            return;
        }

        Map<String, Object> currentMap = claims;

        // Navegar por todos los segmentos excepto el último
        for (int i = 0; i < pathSegments.length - 1; i++) {
            String segment = pathSegments[i];
            Map<String, Object> nextMap = new HashMap<>();
            currentMap.put(segment, nextMap);
            currentMap = nextMap;
        }

        // El último segmento contiene la lista de roles
        currentMap.put(pathSegments[pathSegments.length - 1], roles);
    }
}
