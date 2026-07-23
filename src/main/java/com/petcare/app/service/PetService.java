package com.petcare.app.service;

import com.petcare.app.dto.PetDTO;
import com.petcare.app.entity.Pet;
import com.petcare.app.entity.Role;
import com.petcare.app.entity.User;
import com.petcare.app.exception.BadRequestException;
import com.petcare.app.exception.ResourceNotFoundException;
import com.petcare.app.repository.PetRepository;
import com.petcare.app.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final UserRepository userRepository;

    public PetService(PetRepository petRepository, UserRepository userRepository) {
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    public List<PetDTO> getAllPets(User currentUser) {
        List<Pet> pets;
        if (currentUser.getRole() == Role.ROLE_ADMIN || currentUser.getRole() == Role.ROLE_VET) {
            pets = petRepository.findAll();
        } else {
            pets = petRepository.findByOwnerId(currentUser.getId());
        }
        return pets.stream().map(PetDTO::new).collect(Collectors.toList());
    }

    public PetDTO getPetById(Long id, User currentUser) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with ID: " + id));

        if (currentUser.getRole() == Role.ROLE_OWNER && !pet.getOwner().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Unauthorized access to this pet profile.");
        }

        return new PetDTO(pet);
    }

    @Transactional
    public PetDTO createPet(PetDTO petDTO, User currentUser) {
        User owner;
        if (currentUser.getRole() == Role.ROLE_ADMIN && petDTO.getOwnerId() != null) {
            owner = userRepository.findById(petDTO.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner user not found"));
        } else {
            owner = currentUser;
        }

        Pet pet = new Pet();
        pet.setName(petDTO.getName());
        pet.setSpecies(petDTO.getSpecies());
        pet.setBreed(petDTO.getBreed());
        pet.setAge(petDTO.getAge());
        pet.setGender(petDTO.getGender());
        pet.setWeight(petDTO.getWeight());
        pet.setMicrochipId(petDTO.getMicrochipId());
        pet.setPhotoUrl(petDTO.getPhotoUrl() != null && !petDTO.getPhotoUrl().trim().isEmpty() 
            ? petDTO.getPhotoUrl() 
            : "https://images.unsplash.com/photo-1543466835-00a7907e9de1?auto=format&fit=crop&w=600&q=80");
        pet.setNotes(petDTO.getNotes());
        pet.setOwner(owner);

        Pet saved = petRepository.save(pet);
        return new PetDTO(saved);
    }

    @Transactional
    public PetDTO updatePet(Long id, PetDTO petDTO, User currentUser) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with ID: " + id));

        if (currentUser.getRole() == Role.ROLE_OWNER && !pet.getOwner().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Unauthorized to modify this pet profile.");
        }

        pet.setName(petDTO.getName());
        pet.setSpecies(petDTO.getSpecies());
        pet.setBreed(petDTO.getBreed());
        pet.setAge(petDTO.getAge());
        pet.setGender(petDTO.getGender());
        pet.setWeight(petDTO.getWeight());
        pet.setMicrochipId(petDTO.getMicrochipId());
        if (petDTO.getPhotoUrl() != null) {
            pet.setPhotoUrl(petDTO.getPhotoUrl());
        }
        pet.setNotes(petDTO.getNotes());

        Pet updated = petRepository.save(pet);
        return new PetDTO(updated);
    }

    @Transactional
    public void deletePet(Long id, User currentUser) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with ID: " + id));

        if (currentUser.getRole() == Role.ROLE_OWNER && !pet.getOwner().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Unauthorized to delete this pet profile.");
        }

        petRepository.delete(pet);
    }
}
