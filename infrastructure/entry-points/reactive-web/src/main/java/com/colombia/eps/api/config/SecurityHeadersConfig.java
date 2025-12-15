package com.colombia.eps.api.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class SecurityHeadersConfig implements WebFilter {

    @PostConstruct
    public void init() {
        log.info("SecurityHeadersConfig has been created and initialized");
    }
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        log.info("Applying security headers to the exchange");

        HttpHeaders headers = exchange.getResponse().getHeaders();
        log.info("Existing headers before setting: {}", headers);

        // Headers de seguridad
        headers.set("Content-Security-Policy", "default-src 'self'; frame-ancestors 'self'; form-action 'self'");
        headers.set("Strict-Transport-Security", "max-age=31536000;");
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("Cache-Control", "no-store");
        headers.set("Referrer-Policy", "strict-origin-when-cross-origin");

        // Si es un preflight request (OPTIONS), devolver inmediatamente
        if ("OPTIONS".equals(exchange.getRequest().getMethod().name())) {
            exchange.getResponse().setStatusCode(HttpStatus.OK);
            log.info("Preflight request handled");
            return exchange.getResponse().setComplete();
        }

        log.info("Headers modificados: {}", headers);
        return chain.filter(exchange);
    }
}
