package com.colombia.eps.config;

import com.colombia.eps.api.helper.ReactiveValidator;
import com.colombia.eps.model.procedure.gateways.ProcedureRepositoryModel;
import com.colombia.eps.r2dbc.ProcedureRepository;
import com.colombia.eps.r2dbc.ProcedureRepositoryAdapter;
import com.colombia.eps.r2dbc.gateway.ProcedureGatewayImpl;
import com.colombia.eps.usecase.procedure.ProcedureUseCase;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@Configuration
@ComponentScan(basePackages = {"com.colombia.eps.usecase", "com.colombia.eps.r2dbc", "com.colombia.eps.api"})
@EnableR2dbcRepositories(basePackages = "com.colombia.eps.r2dbc")
public class UseCasesConfig {
        @Bean
        public ProcedureRepositoryModel getProcedureRepositoryModel(ProcedureRepositoryAdapter procedureRepositoryAdapter){
                return new ProcedureGatewayImpl(procedureRepositoryAdapter);
        }

        @Bean
        public ProcedureUseCase procedureUseCase( ProcedureRepositoryModel procedureRepositoryModel){
                return new ProcedureUseCase(procedureRepositoryModel);
        }

        @Bean
        public ProcedureRepositoryAdapter procedureRepositoryAdapter(ProcedureRepository repository, ObjectMapper mapper) {
                return new ProcedureRepositoryAdapter(repository, mapper);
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
}
