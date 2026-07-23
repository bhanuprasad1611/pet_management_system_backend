package com.petcare.app.dto;

import com.petcare.app.entity.MedicalRecord;
import java.time.LocalDate;

public class MedicalRecordDTO {
    private Long id;
    private Long petId;
    private String petName;
    private Long vetId;
    private String vetName;
    private LocalDate visitDate;
    private String diagnosis;
    private String treatment;
    private String vaccineName;
    private LocalDate nextDueDate;
    private String notes;

    public MedicalRecordDTO() {
    }

    public MedicalRecordDTO(MedicalRecord record) {
        this.id = record.getId();
        if (record.getPet() != null) {
            this.petId = record.getPet().getId();
            this.petName = record.getPet().getName();
        }
        if (record.getVet() != null) {
            this.vetId = record.getVet().getId();
            this.vetName = record.getVet().getName();
        }
        this.visitDate = record.getVisitDate();
        this.diagnosis = record.getDiagnosis();
        this.treatment = record.getTreatment();
        this.vaccineName = record.getVaccineName();
        this.nextDueDate = record.getNextDueDate();
        this.notes = record.getNotes();
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public Long getVetId() { return vetId; }
    public void setVetId(Long vetId) { this.vetId = vetId; }

    public String getVetName() { return vetName; }
    public void setVetName(String vetName) { this.vetName = vetName; }

    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getVaccineName() { return vaccineName; }
    public void setVaccineName(String vaccineName) { this.vaccineName = vaccineName; }

    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
