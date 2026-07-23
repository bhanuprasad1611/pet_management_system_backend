package com.petcare.app.dto;

import com.petcare.app.entity.PetServiceEntity;

public class PetServiceDTO {
    private Long id;
    private String title;
    private String category;
    private String description;
    private Double price;
    private Integer durationMinutes;
    private Boolean available;

    public PetServiceDTO() {
    }

    public PetServiceDTO(PetServiceEntity entity) {
        this.id = entity.getId();
        this.title = entity.getTitle();
        this.category = entity.getCategory();
        this.description = entity.getDescription();
        this.price = entity.getPrice();
        this.durationMinutes = entity.getDurationMinutes();
        this.available = entity.getAvailable();
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
}
