package com.petcare.app.controller;

import com.petcare.app.dto.AppointmentDTO;
import com.petcare.app.entity.Appointment;
import com.petcare.app.entity.User;
import com.petcare.app.repository.UserRepository;
import com.petcare.app.service.AppointmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;

    public AppointmentController(
            AppointmentService appointmentService,
            UserRepository userRepository) {

        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(Authentication authentication) {

        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found")
                );
    }

    // =========================
    // GET ALL APPOINTMENTS
    // =========================

    @GetMapping
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments(
            Authentication authentication) {

        try {

            User user = getAuthenticatedUser(authentication);

            System.out.println("=================================");
            System.out.println("Appointment request received");
            System.out.println("User email: " + user.getEmail());
            System.out.println("User role: " + user.getRole());
            System.out.println("User ID: " + user.getId());

            List<AppointmentDTO> appointments =
                    appointmentService.getAllAppointments(user);

            System.out.println(
                    "Appointments loaded successfully: "
                            + appointments.size()
            );

            System.out.println("=================================");

            return ResponseEntity.ok(appointments);

        } catch (Exception e) {

            System.err.println("=================================");
            System.err.println("ERROR LOADING APPOINTMENTS");
            System.err.println("Error message: " + e.getMessage());

            e.printStackTrace();

            System.err.println("=================================");

            throw e;
        }
    }

    // =========================
    // CREATE APPOINTMENT
    // =========================

    @PostMapping
    public ResponseEntity<AppointmentDTO> createAppointment(
            @RequestBody AppointmentDTO dto,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(
                appointmentService.createAppointment(dto, user)
        );
    }

    // =========================
    // UPDATE STATUS
    // =========================

    @PatchMapping("/{id}/status")
    public ResponseEntity<AppointmentDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam Appointment.Status status,
            @RequestParam(required = false) Long vetId,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(
                appointmentService.updateStatus(
                        id,
                        status,
                        vetId,
                        user
                )
        );
    }

    // =========================
    // DELETE APPOINTMENT
    // =========================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        appointmentService.deleteAppointment(id, user);

        return ResponseEntity.noContent().build();
    }
}