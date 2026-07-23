package com.petcare.app.service;

import com.petcare.app.dto.PetServiceDTO;
import com.petcare.app.entity.PetServiceEntity;
import com.petcare.app.exception.ResourceNotFoundException;
import com.petcare.app.repository.PetServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PetServiceCatalogService {

    private final PetServiceRepository petServiceRepository;

    public PetServiceCatalogService(PetServiceRepository petServiceRepository) {
        this.petServiceRepository = petServiceRepository;
    }

    public List<PetServiceDTO> getAvailableServices() {
        return petServiceRepository.findByAvailableTrue()
                .stream().map(PetServiceDTO::new).collect(Collectors.toList());
    }

    public List<PetServiceDTO> getAllServices() {
        return petServiceRepository.findAll()
                .stream().map(PetServiceDTO::new).collect(Collectors.toList());
    }

    @Transactional
    public PetServiceDTO createService(PetServiceDTO dto) {
        PetServiceEntity service = new PetServiceEntity();
        service.setTitle(dto.getTitle());
        service.setCategory(dto.getCategory());
        service.setDescription(dto.getDescription());
        service.setPrice(dto.getPrice());
        service.setDurationMinutes(dto.getDurationMinutes() != null ? dto.getDurationMinutes() : 30);
        service.setAvailable(dto.getAvailable() != null ? dto.getAvailable() : true);

        PetServiceEntity saved = petServiceRepository.save(service);
        return new PetServiceDTO(saved);
    }

    @Transactional
    public PetServiceDTO updateService(Long id, PetServiceDTO dto) {
        PetServiceEntity service = petServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with ID: " + id));

        service.setTitle(dto.getTitle());
        service.setCategory(dto.getCategory());
        service.setDescription(dto.getDescription());
        service.setPrice(dto.getPrice());
        service.setDurationMinutes(dto.getDurationMinutes());
        service.setAvailable(dto.getAvailable());

        PetServiceEntity updated = petServiceRepository.save(service);
        return new PetServiceDTO(updated);
    }

    @Transactional
    public void deleteService(Long id) {
        PetServiceEntity service = petServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with ID: " + id));
        petServiceRepository.delete(service);
    }
}
