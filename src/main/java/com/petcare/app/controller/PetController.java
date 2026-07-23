package com.petcare.app.controller;

import com.petcare.app.dto.PetDTO;
import com.petcare.app.entity.User;
import com.petcare.app.repository.UserRepository;
import com.petcare.app.service.PetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetService petService;
    private final UserRepository userRepository;

    public PetController(PetService petService, UserRepository userRepository) {
        this.petService = petService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    @GetMapping
    public ResponseEntity<List<PetDTO>> getAllPets(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(petService.getAllPets(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDTO> getPetById(@PathVariable Long id, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(petService.getPetById(id, user));
    }

    @PostMapping
    public ResponseEntity<PetDTO> createPet(@Valid @RequestBody PetDTO petDTO, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(petService.createPet(petDTO, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDTO> updatePet(@PathVariable Long id, @Valid @RequestBody PetDTO petDTO, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(petService.updatePet(id, petDTO, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        petService.deletePet(id, user);
        return ResponseEntity.noContent().build();
    }
}
