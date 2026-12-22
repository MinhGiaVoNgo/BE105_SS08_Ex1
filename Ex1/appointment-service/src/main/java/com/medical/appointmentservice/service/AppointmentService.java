package com.medical.appointmentservice.service;

import com.medical.appointmentservice.entity.Appointment;
import com.medical.appointmentservice.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorClientService doctorClientService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorClientService doctorClientService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorClientService = doctorClientService;
    }

    public Appointment createAppointment(Appointment appointment) {
        if (appointment.getPatientId() == null || appointment.getDoctorId() == null) {
            throw new IllegalArgumentException("patientId and doctorId are required");
        }
        doctorClientService.verifyDoctorExists(appointment.getDoctorId());
        if (appointment.getStatus() == null || appointment.getStatus().isBlank()) {
            appointment.setStatus("PENDING");
        }
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}
