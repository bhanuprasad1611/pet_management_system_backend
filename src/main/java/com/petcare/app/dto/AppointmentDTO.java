package com.petcare.app.dto;

import com.petcare.app.entity.Appointment;
import java.time.LocalDateTime;

public class AppointmentDTO {
    private Long id;
    private Long petId;
    private String petName;
    private String petSpecies;
    private Long ownerId;
    private String ownerName;
    private Long vetId;
    private String vetName;
    private String serviceName;
    private LocalDateTime appointmentDate;
    private Appointment.Status status;
    private String reason;

    public AppointmentDTO() {
    }

    public AppointmentDTO(Appointment appointment) {
        this.id = appointment.getId();
        if (appointment.getPet() != null) {
            this.petId = appointment.getPet().getId();
            this.petName = appointment.getPet().getName();
            this.petSpecies = appointment.getPet().getSpecies();
        }
        if (appointment.getOwner() != null) {
            this.ownerId = appointment.getOwner().getId();
            this.ownerName = appointment.getOwner().getName();
        }
        if (appointment.getVet() != null) {
            this.vetId = appointment.getVet().getId();
            this.vetName = appointment.getVet().getName();
        }
        this.serviceName = appointment.getServiceName();
        this.appointmentDate = appointment.getAppointmentDate();
        this.status = appointment.getStatus();
        this.reason = appointment.getReason();
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public String getPetSpecies() { return petSpecies; }
    public void setPetSpecies(String petSpecies) { this.petSpecies = petSpecies; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public Long getVetId() { return vetId; }
    public void setVetId(Long vetId) { this.vetId = vetId; }

    public String getVetName() { return vetName; }
    public void setVetName(String vetName) { this.vetName = vetName; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public LocalDateTime getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDateTime appointmentDate) { this.appointmentDate = appointmentDate; }

    public Appointment.Status getStatus() { return status; }
    public void setStatus(Appointment.Status status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
