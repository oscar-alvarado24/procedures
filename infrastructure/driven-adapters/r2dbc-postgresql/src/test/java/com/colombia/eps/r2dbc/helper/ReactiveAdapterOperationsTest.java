package com.colombia.eps.r2dbc.helper;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.r2dbc.ProcedureRepository;
import com.colombia.eps.r2dbc.ProcedureRepositoryAdapter;
import com.colombia.eps.r2dbc.entity.ProcedureEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Example;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Objects;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ReactiveAdapterOperationsTest {

    private ProcedureRepository repository;
    private ObjectMapper mapper;
    private ReactiveAdapterOperations<Procedure, ProcedureEntity, Long, ProcedureRepository> operations;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ProcedureRepository.class);
        mapper = Mockito.mock(ObjectMapper.class);
        operations = new ReactiveAdapterOperations<Procedure, ProcedureEntity, Long, ProcedureRepository>(repository, mapper, d -> mapper.map(d, Procedure.class)) {};
    }

    @Test
    void saveProcedure() {
    }

}
