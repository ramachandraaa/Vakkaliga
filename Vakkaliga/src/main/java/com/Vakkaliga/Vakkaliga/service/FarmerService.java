package com.Vakkaliga.Vakkaliga.service;

import com.Vakkaliga.Vakkaliga.Farmer;
import com.Vakkaliga.Vakkaliga.repository.FarmerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FarmerService {

    private final FarmerRepository farmerRepository;

    @Autowired
    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    @Transactional
    public Farmer saveFarmer(Farmer farmer) {
        if (farmer.getFID() != null && farmerRepository.existsByFID(farmer.getFID())) {
            throw new IllegalArgumentException("A farmer with this FID already exists");
        }
        return farmerRepository.save(farmer);
    }

    public List<Farmer> getAllFarmers() {
        return farmerRepository.findAll();
    }

    public Optional<Farmer> getFarmerById(Long id) {
        return farmerRepository.findById(id);
    }

    @Transactional
    public Farmer updateFarmer(Long id, Farmer farmerDetails) {
        Farmer farmer = farmerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + id));

        farmer.setName(farmerDetails.getName());
        farmer.setVillage(farmerDetails.getVillage());
        farmer.setLandSize(farmerDetails.getLandSize());
        farmer.setContactInfo(farmerDetails.getContactInfo());
        farmer.setCurrentCrop(farmerDetails.getCurrentCrop());
       // farmer.setFarmingPractices(farmerDetails.getFarmingPractices());

        return farmerRepository.save(farmer);
    }

    @Transactional
    public void deleteFarmer(Long id) {
        if (!farmerRepository.existsById(id)) {
            throw new IllegalArgumentException("Farmer not found with id: " + id);
        }
        farmerRepository.deleteById(id);
    }

    @Transactional
    public List<Farmer> saveMultipleFarmers(List<Farmer> farmers) {
        // Validate for duplicate FIDs in the input list
        Set<String> fidsInRequest = farmers.stream()
            .map(Farmer::getFID)
            .filter(fid -> fid != null)
            .collect(Collectors.toSet());

        if (fidsInRequest.size() < farmers.stream().filter(f -> f.getFID() != null).count()) {
            throw new IllegalArgumentException("Duplicate FIDs found in the input list");
        }

        // Check for existing FIDs in database
        List<String> existingFids = farmerRepository.findByFIDIn(fidsInRequest)
            .stream()
            .map(Farmer::getFID)
            .collect(Collectors.toList());

        if (!existingFids.isEmpty()) {
            throw new IllegalArgumentException("Some farmers with FIDs already exist: " + String.join(", ", existingFids));
        }

        return farmerRepository.saveAll(farmers);
    }

    @Transactional
    public List<Farmer> updateMultipleFarmers(List<Farmer> farmers) {
        List<Farmer> updatedFarmers = new ArrayList<>();

        for (Farmer farmerDetails : farmers) {
            if (farmerDetails.getId() == null) {
                throw new IllegalArgumentException("Farmer ID must be provided for update operation");
            }

            Farmer existingFarmer = farmerRepository.findById(farmerDetails.getId())
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + farmerDetails.getId()));

            // Update the existing farmer with new details
            existingFarmer.setName(farmerDetails.getName());
            existingFarmer.setVillage(farmerDetails.getVillage());
            existingFarmer.setLandSize(farmerDetails.getLandSize());
            existingFarmer.setContactInfo(farmerDetails.getContactInfo());
            existingFarmer.setLatitude(farmerDetails.getLatitude());
            existingFarmer.setLongitude(farmerDetails.getLongitude());
            existingFarmer.setSoilType(farmerDetails.getSoilType());
            existingFarmer.setIrrigationType(farmerDetails.getIrrigationType());
            existingFarmer.setCurrentCrop(farmerDetails.getCurrentCrop());
            existingFarmer.setFarmingPractices(farmerDetails.getFarmingPractices());

            updatedFarmers.add(existingFarmer);
        }

        return farmerRepository.saveAll(updatedFarmers);
    }
}
