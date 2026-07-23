package com.petcare.app.dto;

public class DashboardStatsDTO {
    private long totalUsers;
    private long totalOwners;
    private long totalVets;
    private long totalPets;
    private long totalAppointments;
    private long pendingAppointments;
    private long completedAppointments;
    private long totalMedicalRecords;
    private long totalServices;

    public DashboardStatsDTO() {
    }

    public DashboardStatsDTO(long totalUsers, long totalOwners, long totalVets, long totalPets,
                             long totalAppointments, long pendingAppointments, long completedAppointments,
                             long totalMedicalRecords, long totalServices) {
        this.totalUsers = totalUsers;
        this.totalOwners = totalOwners;
        this.totalVets = totalVets;
        this.totalPets = totalPets;
        this.totalAppointments = totalAppointments;
        this.pendingAppointments = pendingAppointments;
        this.completedAppointments = completedAppointments;
        this.totalMedicalRecords = totalMedicalRecords;
        this.totalServices = totalServices;
    }

    // Getters & Setters
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalOwners() { return totalOwners; }
    public void setTotalOwners(long totalOwners) { this.totalOwners = totalOwners; }

    public long getTotalVets() { return totalVets; }
    public void setTotalVets(long totalVets) { this.totalVets = totalVets; }

    public long getTotalPets() { return totalPets; }
    public void setTotalPets(long totalPets) { this.totalPets = totalPets; }

    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }

    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }

    public long getCompletedAppointments() { return completedAppointments; }
    public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }

    public long getTotalMedicalRecords() { return totalMedicalRecords; }
    public void setTotalMedicalRecords(long totalMedicalRecords) { this.totalMedicalRecords = totalMedicalRecords; }

    public long getTotalServices() { return totalServices; }
    public void setTotalServices(long totalServices) { this.totalServices = totalServices; }
}
