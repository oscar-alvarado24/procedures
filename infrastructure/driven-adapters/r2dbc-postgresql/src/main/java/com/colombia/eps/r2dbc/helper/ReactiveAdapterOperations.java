package com.colombia.eps.r2dbc.helper;

import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.reflect.ParameterizedType;
import java.util.function.Function;


@Slf4j
public abstract class ReactiveAdapterOperations<E, D, I, R extends R2dbcRepository<D, I> & ReactiveQueryByExampleExecutor<D>> {
    protected R repository;
    protected ObjectMapper mapper;
    private final Class<D> dataClass;
    private final Function<D, E> toEntityFn;


    @SuppressWarnings("unchecked")
    protected ReactiveAdapterOperations(R repository, ObjectMapper mapper, Function<D, E> toEntityFn) {
        this.repository = repository;
        this.mapper = mapper;
        ParameterizedType genericSuperclass = (ParameterizedType) this.getClass().getGenericSuperclass();
        this.dataClass = (Class<D>) genericSuperclass.getActualTypeArguments()[1];
        this.toEntityFn = toEntityFn;
    }

    protected D toEntity(E model) {
        return mapper.map(model, dataClass);
    }

    protected E toModel(D entity) {
        return entity != null ? toEntityFn.apply(entity) : null;
    }

    public Flux<D> saveProcedures(Flux<E> data) {
        return data
                .doOnNext(modelo -> log.info("MODELO: {}", modelo))
                .map(this::toEntity)
                .doOnNext(entidad -> log.info("ENTIDAD: {}", entidad))
                .flatMap(repository::save)
                .doOnError(error -> log.error("ERROR: ", error));
    }

    public Mono<D> getProcedureById(I id) {
        return repository.findById(id);
    }

    public Mono<D> saveProcedure(D data) {
        return repository.save(data);

    }
}
