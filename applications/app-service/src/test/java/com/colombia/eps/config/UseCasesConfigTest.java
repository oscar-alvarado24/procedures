package com.colombia.eps.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;


final class UseCasesConfigTest {

    @Test
    void testUseCaseBeansExist() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {

            Map<String, Object> properties = new HashMap<>();
            properties.put("spring.security.oauth2.resourceserver.jwt.issuer-uri", "https://issuer-url.com");
            properties.put("spring.security.oauth2.resourceserver.jwt.client-id", "test-client");
            properties.put("jwt.json-exp-roles", "{\"roles\":[\"ROLE_USER\"]}");

            MapPropertySource propertySource = new MapPropertySource("testProperties", properties);
            context.getEnvironment().getPropertySources().addFirst(propertySource);
            context.getEnvironment().setActiveProfiles("test");
            context.register(TestConfig.class);
            context.refresh();

            String[] beanNames = context.getBeanDefinitionNames();

            boolean useCaseBeanFound = false;
            for (String beanName : beanNames) {
                if (beanName.endsWith("UseCase")) {
                    useCaseBeanFound = true;
                    break;
                }
            }

            assertTrue(useCaseBeanFound, "No beans ending with 'Use Case' were found");
        }
    }

    @Configuration
    @Import({UseCasesConfig.class, ObjectMapperConfig.class})
    public static class TestConfig {
        @Bean
        public com.fasterxml.jackson.databind.ObjectMapper jacksonObjectMapper() {
            return new com.fasterxml.jackson.databind.ObjectMapper();
        }
}

}