package com.petcare.app.controller;

import com.petcare.app.dto.PetServiceDTO;
import com.petcare.app.service.PetServiceCatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class PetServiceController {

    private final PetServiceCatalogService catalogService;

    public PetServiceController(PetServiceCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/public")
    public ResponseEntity<List<PetServiceDTO>> getPublicServices() {
        return ResponseEntity.ok(catalogService.getAvailableServices());
    }

    @GetMapping
    public ResponseEntity<List<PetServiceDTO>> getAllServices() {
        return ResponseEntity.ok(catalogService.getAllServices());
    }

    @PostMapping
    public ResponseEntity<PetServiceDTO> createService(@RequestBody PetServiceDTO dto) {
        return ResponseEntity.ok(catalogService.createService(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetServiceDTO> updateService(@PathVariable Long id, @RequestBody PetServiceDTO dto) {
        return ResponseEntity.ok(catalogService.updateService(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        catalogService.deleteService(id);
        return ResponseEntity.noContent().build();
    }
}
