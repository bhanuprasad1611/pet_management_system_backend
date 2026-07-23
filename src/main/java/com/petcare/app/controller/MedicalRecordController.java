package com.petcare.app.controller;

import com.petcare.app.dto.MedicalRecordDTO;
import com.petcare.app.entity.User;
import com.petcare.app.repository.UserRepository;
import com.petcare.app.service.MedicalRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final UserRepository userRepository;

    public MedicalRecordController(MedicalRecordService medicalRecordService, UserRepository userRepository) {
        this.medicalRecordService = medicalRecordService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    @GetMapping
    public ResponseEntity<List<MedicalRecordDTO>> getAllRecords(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(medicalRecordService.getAllRecords(user));
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<MedicalRecordDTO>> getRecordsByPet(@PathVariable Long petId, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(medicalRecordService.getRecordsByPet(petId, user));
    }

    @PostMapping
    public ResponseEntity<MedicalRecordDTO> createRecord(@RequestBody MedicalRecordDTO dto, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(medicalRecordService.createRecord(dto, user));
    }
}
