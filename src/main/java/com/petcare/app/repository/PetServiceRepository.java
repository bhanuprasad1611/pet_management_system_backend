package com.petcare.app.repository;

import com.petcare.app.entity.PetServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetServiceRepository extends JpaRepository<PetServiceEntity, Long> {

    List<PetServiceEntity> findByAvailableTrue();

    List<PetServiceEntity> findByCategoryIgnoreCase(String category);
}
