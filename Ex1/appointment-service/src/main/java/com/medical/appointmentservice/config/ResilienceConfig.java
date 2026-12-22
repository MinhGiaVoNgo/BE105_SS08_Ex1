package com.medical.appointmentservice.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ResilienceConfig {

    private static final Logger logger = LoggerFactory.getLogger(ResilienceConfig.class);

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public ResilienceConfig(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @PostConstruct
    public void registerCircuitBreakerEventLogger() {
        circuitBreakerRegistry.circuitBreaker("doctorServiceCB")
                .getEventPublisher()
                .onStateTransition(event -> {
                    String msg = String.format("[CircuitBreaker] doctorServiceCB chuyen trang thai: %s",
                            event.getStateTransition());
                    System.out.println(msg);
                    logger.warn(msg);
                });
    }
}
