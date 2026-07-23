package com.petcare.app.service;

import com.petcare.app.dto.DashboardStatsDTO;
import com.petcare.app.entity.Appointment;
import com.petcare.app.entity.Role;
import com.petcare.app.repository.*;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PetServiceRepository petServiceRepository;

    public DashboardService(UserRepository userRepository,
                            PetRepository petRepository,
                            AppointmentRepository appointmentRepository,
                            MedicalRecordRepository medicalRecordRepository,
                            PetServiceRepository petServiceRepository) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.petServiceRepository = petServiceRepository;
    }

    public DashboardStatsDTO getStats() {
        long totalUsers = userRepository.count();
        long totalOwners = userRepository.findByRole(Role.ROLE_OWNER).size();
        long totalVets = userRepository.findByRole(Role.ROLE_VET).size();
        long totalPets = petRepository.count();
        long totalAppointments = appointmentRepository.count();
        long pendingAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getStatus() == Appointment.Status.PENDING).count();
        long completedAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getStatus() == Appointment.Status.COMPLETED).count();
        long totalMedicalRecords = medicalRecordRepository.count();
        long totalServices = petServiceRepository.count();

        return new DashboardStatsDTO(
                totalUsers, totalOwners, totalVets, totalPets,
                totalAppointments, pendingAppointments, completedAppointments,
                totalMedicalRecords, totalServices
        );
    }
}
