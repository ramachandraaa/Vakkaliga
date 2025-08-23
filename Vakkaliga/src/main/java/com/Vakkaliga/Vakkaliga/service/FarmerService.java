package com.Vakkaliga.Vakkaliga.service;

import com.Vakkaliga.Vakkaliga.Farmer;
import com.Vakkaliga.Vakkaliga.Retailer;
import com.Vakkaliga.Vakkaliga.Crop;
import com.Vakkaliga.Vakkaliga.repository.FarmerRepository;
import com.Vakkaliga.Vakkaliga.repository.RetailerRepository;
import com.Vakkaliga.Vakkaliga.repository.CropRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FarmerService {

    private final FarmerRepository farmerRepository;
    private final RetailerRepository retailerRepository;
    private final PasswordEncoder passwordEncoder;
    private final CropRepository cropRepository;

    @Autowired
    public FarmerService(FarmerRepository farmerRepository, RetailerRepository retailerRepository, PasswordEncoder passwordEncoder, CropRepository cropRepository) {
        this.farmerRepository = farmerRepository;
        this.retailerRepository = retailerRepository;
        this.passwordEncoder = passwordEncoder;
        this.cropRepository = cropRepository;
    }

    @Transactional
    public Farmer saveFarmer(Farmer farmer) {
        if (farmer.getFID() != null && farmerRepository.existsByFID(farmer.getFID())) {
            throw new IllegalArgumentException("A farmer with this FID already exists");
        }
        if (farmer.getPassword() != null && !farmer.getPassword().isBlank() && !farmer.getPassword().startsWith("$2")) {
            farmer.setPassword(passwordEncoder.encode(farmer.getPassword()));
        }
        return farmerRepository.save(farmer);
    }

    public List<Farmer> getAllFarmers() {
        return farmerRepository.findAll();
    }

    public Optional<Farmer> getFarmerById(Long id) {
        return farmerRepository.findById(id);
    }

    public Optional<Farmer> getFarmerByFID(String fid) {
        return farmerRepository.findByFID(fid);
    }

    public Farmer loginByFID(String fid) {
        return farmerRepository.findByFID(fid)
                .orElseThrow(() -> new IllegalArgumentException("Invalid FID"));
    }

    public Farmer authenticate(String fid, String rawPassword) {
        Farmer farmer = farmerRepository.findByFID(fid)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (farmer.getPassword() == null || !passwordEncoder.matches(rawPassword, farmer.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return farmer;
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
        if (farmerDetails.getPassword() != null && !farmerDetails.getPassword().isBlank()) {
            farmer.setPassword(passwordEncoder.encode(farmerDetails.getPassword()));
        }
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
        try {
            Set<String> fidsInRequest = farmers.stream()
                .map(Farmer::getFID)
                .filter(fid -> fid != null)
                .collect(Collectors.toSet());

            if (fidsInRequest.size() < farmers.stream().filter(f -> f.getFID() != null).count()) {
                throw new IllegalArgumentException("Duplicate FIDs found in the input list");
            }

            List<String> existingFids = farmerRepository.findByFIDIn(fidsInRequest)
                .stream()
                .map(Farmer::getFID)
                .collect(Collectors.toList());

            if (!existingFids.isEmpty()) {
                throw new IllegalArgumentException("Some farmers with FIDs already exist: " + String.join(", ", existingFids));
            }

            for (Farmer farmer : farmers) {
                if (farmer.getCurrentCrop() != null && farmer.getCurrentCrop().getId() == null) {
                    farmer.setCurrentCrop(null);
                }
                if (farmer.getFarmingPractices() != null && farmer.getFarmingPractices().getId() == null) {
                    farmer.setFarmingPractices(null);
                }
                if (farmer.getPassword() != null && !farmer.getPassword().startsWith("$2")) {
                    farmer.setPassword(passwordEncoder.encode(farmer.getPassword()));
                }
            }

            return farmerRepository.saveAll(farmers);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error saving farmers: " + e.getMessage());
        }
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
            if (farmerDetails.getPassword() != null && !farmerDetails.getPassword().isBlank()) {
                existingFarmer.setPassword(passwordEncoder.encode(farmerDetails.getPassword()));
            }
            updatedFarmers.add(existingFarmer);
        }

        return farmerRepository.saveAll(updatedFarmers);
    }

    @Transactional
    public Farmer sellCrop(Long farmerId, com.Vakkaliga.Vakkaliga.Crop crop) {
        Farmer farmer = farmerRepository.findById(farmerId)
            .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + farmerId));
        farmer.setSellingCrop(crop);
        return farmerRepository.save(farmer);
    }

    public List<Retailer> listPotentialBuyers(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
            .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + farmerId));
        if (farmer.getSellingCrop() == null && farmer.getCurrentCrop() == null) {
            return Collections.emptyList();
        }
        Long cropId = farmer.getSellingCrop() != null ? farmer.getSellingCrop().getId() : farmer.getCurrentCrop().getId();
        if (cropId == null) return Collections.emptyList();
        return retailerRepository.findByBuyingCropId(cropId);
    }

    /**
     * Register a new farmer OR set an initial password for an existing farmer (identified by FID) whose password is not yet set.
     * Rules:
     *  - If FID not present in DB: create new farmer with encoded password.
     *  - If FID exists and password field is null/blank: set encoded password and update other non-null fields.
     *  - If FID exists and password already set: throw error instructing to login instead.
     */
    @Transactional
    public Farmer registerOrSetInitialPassword(Farmer input) {
        if (input.getFID() == null || input.getFID().isBlank()) {
            throw new IllegalArgumentException("FID is required");
        }
        if (input.getPassword() == null || input.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        Optional<Farmer> existingOpt = farmerRepository.findByFID(input.getFID());
        if (existingOpt.isEmpty()) {
            // New farmer
            Farmer toCreate = new Farmer();
            toCreate.setFID(input.getFID());
            toCreate.setName(input.getName());
            toCreate.setVillage(input.getVillage());
            toCreate.setLandSize(input.getLandSize());
            toCreate.setContactInfo(input.getContactInfo());
            toCreate.setLatitude(input.getLatitude());
            toCreate.setLongitude(input.getLongitude());
            toCreate.setSoilType(input.getSoilType());
            toCreate.setIrrigationType(input.getIrrigationType());
            if (input.getCurrentCrop() != null && input.getCurrentCrop().getId() != null) {
                toCreate.setCurrentCrop(input.getCurrentCrop());
            }
            if (input.getFarmingPractices() != null && input.getFarmingPractices().getId() != null) {
                toCreate.setFarmingPractices(input.getFarmingPractices());
            }
            toCreate.setPassword(passwordEncoder.encode(input.getPassword()));
            return farmerRepository.save(toCreate);
        }
        Farmer existing = existingOpt.get();
        // If password already set (non-null & non-blank)
        if (existing.getPassword() != null && !existing.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password already set for this FID. Please login instead.");
        }
        // Set initial password and optionally update profile fields if provided
        existing.setPassword(passwordEncoder.encode(input.getPassword()));
        if (input.getName() != null) existing.setName(input.getName());
        if (input.getVillage() != null) existing.setVillage(input.getVillage());
        if (input.getLandSize() != 0) existing.setLandSize(input.getLandSize());
        if (input.getContactInfo() != null) existing.setContactInfo(input.getContactInfo());
        if (input.getLatitude() != 0) existing.setLatitude(input.getLatitude());
        if (input.getLongitude() != 0) existing.setLongitude(input.getLongitude());
        if (input.getSoilType() != null) existing.setSoilType(input.getSoilType());
        if (input.getIrrigationType() != null) existing.setIrrigationType(input.getIrrigationType());
        if (input.getCurrentCrop() != null && input.getCurrentCrop().getId() != null) existing.setCurrentCrop(input.getCurrentCrop());
        if (input.getFarmingPractices() != null && input.getFarmingPractices().getId() != null) existing.setFarmingPractices(input.getFarmingPractices());
        return farmerRepository.save(existing);
    }

    @Transactional
    public Farmer updateCurrentCropAndLandSize(Long farmerId, Long cropId, double landSize) {
        if (landSize <= 0) throw new IllegalArgumentException("Land size must be positive");
        Farmer farmer = farmerRepository.findById(farmerId)
            .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + farmerId));
        Crop crop = cropRepository.findById(cropId)
            .orElseThrow(() -> new IllegalArgumentException("Crop not found with id: " + cropId));
        farmer.setCurrentCrop(crop);
        farmer.setLandSize(landSize);
        return farmerRepository.save(farmer);
    }
}
