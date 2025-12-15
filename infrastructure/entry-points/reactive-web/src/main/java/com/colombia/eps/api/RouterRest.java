package com.colombia.eps.api;

import com.colombia.eps.api.helper.Constants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {
    @Bean
    public RouterFunction<ServerResponse> routerFunction(Handler handler) {
        return route(GET(Constants.ENDPOINT_GET_PROCEDURES_BY_PATIENT_FOR_FRONT), handler::getProcedureByPatientForFrontPresentation)
                .andRoute(GET(Constants.ENDPOINT_GET_PROCEDURES_BY_PATIENT_FOR_HISTORY),handler::getProcedureByPatientForHistory)
                .andRoute(POST(Constants.ENDPOINT_SAVE_PROCEDURES),handler::saveProcedures)
                .andRoute(GET(Constants.ENDPOINT_GET_PROCEDURES_BY_DOCTORS),handler::getProceduresByDoctors)
                .andRoute(PUT(Constants.ENDPOINT_UPDATE_DATE_IN_PROCEDURE),handler::updateDateInProcedure)
                .andRoute(PUT(Constants.ENDPOINT_UPDATE_STATUS_IN_PROCEDURE),handler::updateStatusInProcedure);
    }
}
