package com.medical.appointmentservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.appointmentservice.entity.Appointment;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:appt_cb_ex1;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class CircuitBreakerEx1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockBean
    private RestTemplate restTemplate;

    @BeforeEach
    void resetCircuitBreaker() {
        circuitBreakerRegistry.circuitBreaker("doctorServiceCB").reset();
    }

    @Test
    void circuitOpensAfterFiveFailuresAndFailsFastOnSixthCall() throws Exception {
        when(restTemplate.getForEntity("http://doctor-service/api/v1/doctors/1", Object.class))
                .thenThrow(new ResourceAccessException("Connection refused: doctor-service is down"));

        Appointment req = new Appointment(null, 1L, 1L, LocalDateTime.of(2026, 12, 25, 9, 0), "Kham tong quat", "PENDING");
        String payload = objectMapper.writeValueAsString(req);

        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("doctorServiceCB");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/appointments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isServiceUnavailable());
        }

        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // 6th call should fail fast without calling RestTemplate again
        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("OPEN")));

        verify(restTemplate, times(5)).getForEntity("http://doctor-service/api/v1/doctors/1", Object.class);
    }
}
