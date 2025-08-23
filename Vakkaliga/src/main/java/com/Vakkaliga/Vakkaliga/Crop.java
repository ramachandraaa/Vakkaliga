package com.Vakkaliga.Vakkaliga;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "crops")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "farmers"})
public class Crop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "season")
    private String season;

    @Column(name = "growth_duration")
    private Integer growthDuration;

    @Column(name = "water_requirement")
    private Double waterRequirement;

    @Column(name = "optimal_temperature")
    private Double optimalTemperature;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "type")
    private String type;

    @Column(name = "yield")
    private Double yield;

    @OneToMany(mappedBy = "currentCrop")
    @JsonIgnoreProperties({"currentCrop", "sellingCrop", "farmingPractices", "retailers", "password"})
    private Set<Farmer> farmers = new HashSet<>();

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public Integer getGrowthDuration() {
        return growthDuration;
    }

    public void setGrowthDuration(Integer growthDuration) {
        this.growthDuration = growthDuration;
    }

    public Double getWaterRequirement() {
        return waterRequirement;
    }

    public void setWaterRequirement(Double waterRequirement) {
        this.waterRequirement = waterRequirement;
    }

    public Double getOptimalTemperature() {
        return optimalTemperature;
    }

    public void setOptimalTemperature(Double optimalTemperature) {
        this.optimalTemperature = optimalTemperature;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getYield() {
        return yield;
    }

    public void setYield(Double yield) {
        this.yield = yield;
    }

    public Set<Farmer> getFarmers() {
        return farmers;
    }

    public void setFarmers(Set<Farmer> farmers) {
        this.farmers = farmers;
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Crop crop = (Crop) o;
        return Objects.equals(id, crop.id) && Objects.equals(name, crop.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
