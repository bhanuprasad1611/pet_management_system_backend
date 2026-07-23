package com.petcare.app.service;

import com.petcare.app.dto.MedicalRecordDTO;
import com.petcare.app.entity.MedicalRecord;
import com.petcare.app.entity.Pet;
import com.petcare.app.entity.Role;
import com.petcare.app.entity.User;
import com.petcare.app.exception.BadRequestException;
import com.petcare.app.exception.ResourceNotFoundException;
import com.petcare.app.repository.MedicalRecordRepository;
import com.petcare.app.repository.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PetRepository petRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository, PetRepository petRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.petRepository = petRepository;
    }

    public List<MedicalRecordDTO> getRecordsByPet(Long petId, User currentUser) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with ID: " + petId));

        if (currentUser.getRole() == Role.ROLE_OWNER && !pet.getOwner().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Unauthorized access to medical record.");
        }

        return medicalRecordRepository.findByPetIdOrderByVisitDateDesc(petId)
                .stream().map(MedicalRecordDTO::new).collect(Collectors.toList());
    }

    public List<MedicalRecordDTO> getAllRecords(User currentUser) {
        List<MedicalRecord> list;
        if (currentUser.getRole() == Role.ROLE_VET) {
            list = medicalRecordRepository.findByVetId(currentUser.getId());
            if (list.isEmpty()) {
                list = medicalRecordRepository.findAll();
            }
        } else if (currentUser.getRole() == Role.ROLE_ADMIN) {
            list = medicalRecordRepository.findAll();
        } else {
            // Owner gets all records for their pets
            list = medicalRecordRepository.findAll().stream()
                    .filter(r -> r.getPet().getOwner().getId().equals(currentUser.getId()))
                    .collect(Collectors.toList());
        }
        return list.stream().map(MedicalRecordDTO::new).collect(Collectors.toList());
    }

    @Transactional
    public MedicalRecordDTO createRecord(MedicalRecordDTO dto, User currentUser) {
        if (currentUser.getRole() != Role.ROLE_VET && currentUser.getRole() != Role.ROLE_ADMIN) {
            throw new BadRequestException("Only licensed veterinarians or administrators can create medical records.");
        }

        Pet pet = petRepository.findById(dto.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with ID: " + dto.getPetId()));

        MedicalRecord rec = new MedicalRecord();
        rec.setPet(pet);
        rec.setVet(currentUser);
        rec.setVisitDate(dto.getVisitDate() != null ? dto.getVisitDate() : LocalDate.now());
        rec.setDiagnosis(dto.getDiagnosis());
        rec.setTreatment(dto.getTreatment());
        rec.setVaccineName(dto.getVaccineName());
        rec.setNextDueDate(dto.getNextDueDate());
        rec.setNotes(dto.getNotes());

        MedicalRecord saved = medicalRecordRepository.save(rec);
        return new MedicalRecordDTO(saved);
    }
}
