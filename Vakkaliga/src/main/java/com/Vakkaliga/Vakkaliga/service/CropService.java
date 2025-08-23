package com.Vakkaliga.Vakkaliga.service;

import com.Vakkaliga.Vakkaliga.Crop;
import com.Vakkaliga.Vakkaliga.repository.CropRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CropService {
    @Autowired
    private CropRepository cropRepository;

    public List<Crop> getAllCrops() {
        return cropRepository.findAll();
    }

    public Optional<Crop> getCropById(Long id) {
        return cropRepository.findById(id);
    }

    public Crop createCrop(Crop crop) {
        return cropRepository.save(crop);
    }

    public Crop updateCrop(Long id, Crop cropDetails) {
        return cropRepository.findById(id).map(crop -> {
            crop.setName(cropDetails.getName());
            crop.setType(cropDetails.getType());
            crop.setSeason(cropDetails.getSeason());
            crop.setYield(cropDetails.getYield());
            return cropRepository.save(crop);
        }).orElse(null);
    }

    public boolean deleteCrop(Long id) {
        if (cropRepository.existsById(id)) {
            cropRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Crop> addMultipleCrops(List<Crop> crops) {
        return cropRepository.saveAll(crops);
    }
}
