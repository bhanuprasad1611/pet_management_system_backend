package com.petcare.app.service;

import com.petcare.app.dto.AppointmentDTO;
import com.petcare.app.entity.Appointment;
import com.petcare.app.entity.Pet;
import com.petcare.app.entity.Role;
import com.petcare.app.entity.User;
import com.petcare.app.exception.BadRequestException;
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

            // Admin can view everything
            list = appointmentRepository.findAll();

        } else if (currentUser.getRole() == Role.ROLE_VET) {

            // Vet first sees appointments assigned to them
            list = appointmentRepository
                    .findByVetIdOrderByAppointmentDateDesc(
                            currentUser.getId()
                    );

            // Keep your existing scheduling behavior:
            // if nothing is assigned, show appointments
            // available in the system.
            if (list.isEmpty()) {
                list = appointmentRepository.findAll();
            }

        } else {

            // Owner only sees their own appointments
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

        // Vet should not create owner appointments
        if (currentUser.getRole() == Role.ROLE_VET) {
            throw new BadRequestException(
                    "Veterinarians are not allowed to create appointments."
            );
        }

        if (dto.getPetId() == null) {
            throw new BadRequestException(
                    "Pet ID is required."
            );
        }

        Pet pet = petRepository.findById(dto.getPetId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pet not found with ID: " + dto.getPetId()
                        )
                );

        // Owner can only create appointment for their own pet
        if (currentUser.getRole() == Role.ROLE_OWNER &&
                !pet.getOwner().getId().equals(currentUser.getId())) {

            throw new BadRequestException(
                    "You can only schedule appointments for your own pets."
            );
        }

        User owner = pet.getOwner();

        User vet = null;

        // Optional vet selection
        if (dto.getVetId() != null) {

            vet = userRepository.findById(dto.getVetId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Veterinarian not found."
                            )
                    );

            // Selected user must actually be a vet
            if (vet.getRole() != Role.ROLE_VET) {
                throw new BadRequestException(
                        "Selected user is not a veterinarian."
                );
            }
        }

        Appointment appt = new Appointment();

        appt.setPet(pet);
        appt.setOwner(owner);
        appt.setVet(vet);

        appt.setServiceName(
                dto.getServiceName() != null &&
                !dto.getServiceName().trim().isEmpty()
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

        // Owners cannot confirm/complete/change appointment status
        if (currentUser.getRole() == Role.ROLE_OWNER) {

            throw new BadRequestException(
                    "Pet owners are not allowed to update appointment status."
            );
        }

        if (status == null) {
            throw new BadRequestException(
                    "Appointment status is required."
            );
        }

        // Vet can only work with their own appointment
        // or claim an unassigned appointment.
        if (currentUser.getRole() == Role.ROLE_VET) {

            if (appt.getVet() != null &&
                    !appt.getVet().getId().equals(currentUser.getId())) {

                throw new BadRequestException(
                        "This appointment is assigned to another veterinarian."
                );
            }

            if (appt.getVet() == null) {
                appt.setVet(currentUser);
            }

            // Vet cannot manually assign another vet
            if (vetId != null &&
                    !vetId.equals(currentUser.getId())) {

                throw new BadRequestException(
                        "Veterinarians cannot assign appointments to another veterinarian."
                );
            }
        }

        // Admin can assign any valid vet
        if (currentUser.getRole() == Role.ROLE_ADMIN &&
                vetId != null) {

            User vet = userRepository.findById(vetId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Veterinarian not found."
                            )
                    );

            if (vet.getRole() != Role.ROLE_VET) {
                throw new BadRequestException(
                        "Selected user is not a veterinarian."
                );
            }

            appt.setVet(vet);
        }

        appt.setStatus(status);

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
                                        "Appointment not found with ID: " + id
                                )
                        );

        // Vet cannot delete appointments
        if (currentUser.getRole() == Role.ROLE_VET) {

            throw new BadRequestException(
                    "Veterinarians are not allowed to delete appointments."
            );
        }

        // Owner can only delete their own appointment
        if (currentUser.getRole() == Role.ROLE_OWNER &&
                !appt.getOwner().getId().equals(currentUser.getId())) {

            throw new BadRequestException(
                    "You are not allowed to delete this appointment."
            );
        }

        appointmentRepository.delete(appt);
    }
}