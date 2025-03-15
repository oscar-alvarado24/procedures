package com.colombia.eps.r2dbc.helper;

import com.colombia.eps.model.procedure.Procedure;
import com.colombia.eps.r2dbc.entity.ProcedureEntity;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Example;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.reflect.ParameterizedType;
import java.util.function.Function;

public abstract class ReactiveAdapterOperations<E, D, I, R extends ReactiveCrudRepository<D, I> & ReactiveQueryByExampleExecutor<D>> {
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
        return repository.saveAll(data.map(this::toEntity));
    }

    public Mono<D> getProcedureById(I id) {
        return repository.findById(id);
    }

    public Mono<D> saveProcedure(D data) {
        return repository.save(data);

    }
}
