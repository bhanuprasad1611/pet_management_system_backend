package com.petcare.app.service;

import com.petcare.app.dto.AppointmentDTO;
import com.petcare.app.entity.Appointment;
import com.petcare.app.entity.Pet;
import com.petcare.app.entity.Role;
import com.petcare.app.entity.User;
import com.petcare.app.exception.ResourceNotFoundException;
import com.petcare.app.repository.AppointmentRepository;
import com.petcare.app.repository.PetRepository;
import com.petcare.app.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PetRepository petRepository,
            UserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    // ============================
    // GET ALL APPOINTMENTS
    // ============================

    @Transactional(readOnly = true)
    public List<AppointmentDTO> getAllAppointments(User currentUser) {

        List<Appointment> list;

        if (currentUser.getRole() == Role.ROLE_ADMIN) {

            list = appointmentRepository.findAll();

        } else if (currentUser.getRole() == Role.ROLE_VET) {

            list = appointmentRepository
                    .findByVetIdOrderByAppointmentDateDesc(
                            currentUser.getId()
                    );

            // Show all appointments for vet scheduling
            if (list.isEmpty()) {
                list = appointmentRepository.findAll();
            }

        } else {

            // Pet owner only sees their appointments
            list = appointmentRepository
                    .findByOwnerIdOrderByAppointmentDateDesc(
                            currentUser.getId()
                    );
        }

        return list.stream()
                .map(AppointmentDTO::new)
                .collect(Collectors.toList());
    }

    // ============================
    // CREATE APPOINTMENT
    // ============================

    @Transactional
    public AppointmentDTO createAppointment(
            AppointmentDTO dto,
            User currentUser) {

        Pet pet = petRepository.findById(dto.getPetId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pet not found with ID: " + dto.getPetId()
                        )
                );

        User owner = pet.getOwner();

        User vet = null;

        if (dto.getVetId() != null) {
            vet = userRepository
                    .findById(dto.getVetId())
                    .orElse(null);
        }

        Appointment appt = new Appointment();

        appt.setPet(pet);
        appt.setOwner(owner);
        appt.setVet(vet);

        appt.setServiceName(
                dto.getServiceName() != null
                        ? dto.getServiceName()
                        : "General Consultation"
        );

        appt.setAppointmentDate(
                dto.getAppointmentDate() != null
                        ? dto.getAppointmentDate()
                        : LocalDateTime.now().plusDays(1)
        );

        appt.setStatus(Appointment.Status.PENDING);

        appt.setReason(dto.getReason());

        Appointment saved =
                appointmentRepository.save(appt);

        return new AppointmentDTO(saved);
    }

    // ============================
    // UPDATE APPOINTMENT STATUS
    // ============================

    @Transactional
    public AppointmentDTO updateStatus(
            Long id,
            Appointment.Status status,
            Long vetId,
            User currentUser) {

        Appointment appt =
                appointmentRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Appointment not found with ID: " + id
                                )
                        );

        appt.setStatus(status);

        if (vetId != null) {

            User vet = userRepository
                    .findById(vetId)
                    .orElse(null);

            if (vet != null &&
                    vet.getRole() == Role.ROLE_VET) {

                appt.setVet(vet);
            }

        } else if (
                currentUser.getRole() == Role.ROLE_VET &&
                appt.getVet() == null) {

            appt.setVet(currentUser);
        }

        Appointment updated =
                appointmentRepository.save(appt);

        return new AppointmentDTO(updated);
    }

    // ============================
    // DELETE APPOINTMENT
    // ============================

    @Transactional
    public void deleteAppointment(
            Long id,
            User currentUser) {

        Appointment appt =
                appointmentRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Appointment not found"
                                )
                        );

        appointmentRepository.delete(appt);
    }
}