package com.medical.appointmentservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class DoctorClientService {

    private static final Logger logger = LoggerFactory.getLogger(DoctorClientService.class);
    private static final String DOCTOR_SERVICE_URL = "http://doctor-service/api/v1/doctors/";

    private final RestTemplate restTemplate;

    public DoctorClientService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "doctorServiceCB")
    public Object verifyDoctorExists(Long doctorId) {
        logger.info("Calling doctor-service for doctorId={}", doctorId);
        return restTemplate.getForEntity(DOCTOR_SERVICE_URL + doctorId, Object.class).getBody();
    }
}
