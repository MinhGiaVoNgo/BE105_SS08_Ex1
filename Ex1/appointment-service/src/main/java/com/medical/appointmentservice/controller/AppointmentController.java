package com.medical.appointmentservice.controller;

import com.medical.appointmentservice.entity.Appointment;
import com.medical.appointmentservice.service.AppointmentService;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public AppointmentController(AppointmentService appointmentService,
                                 CircuitBreakerRegistry circuitBreakerRegistry) {
        this.appointmentService = appointmentService;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(@RequestBody Appointment appointment) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.createAppointment(appointment));
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/circuit-state")
    public ResponseEntity<Map<String, Object>> getCircuitBreakerState() {
        var cb = circuitBreakerRegistry.circuitBreaker("doctorServiceCB");
        return ResponseEntity.ok(Map.of(
                "name", cb.getName(),
                "state", cb.getState().name(),
                "failureRate", cb.getMetrics().getFailureRate(),
                "numberOfFailedCalls", cb.getMetrics().getNumberOfFailedCalls()
        ));
    }
}
