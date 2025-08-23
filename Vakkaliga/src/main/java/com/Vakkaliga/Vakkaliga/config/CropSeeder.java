package com.Vakkaliga.Vakkaliga.config;

import com.Vakkaliga.Vakkaliga.Crop;
import com.Vakkaliga.Vakkaliga.repository.CropRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CropSeeder implements CommandLineRunner {

    private final CropRepository cropRepository;

    public CropSeeder(CropRepository cropRepository) {
        this.cropRepository = cropRepository;
    }

    @Override
    public void run(String... args) {
        List<String> names = Arrays.asList(
                "Wheat","Rice","Maize","Cotton","Sugarcane",
                "Soybean","Groundnut","Pulses","Millet","Barley"
        );
        // Create a map for quick existence check
        Set<String> existing = new HashSet<>();
        cropRepository.findAll().forEach(c -> existing.add(c.getName()));
        int added = 0;
        for (String n : names) {
            if (!existing.contains(n)) {
                Crop c = new Crop();
                c.setName(n);
                c.setSeason("Kharif/Rabi");
                c.setGrowthDuration(90 + new Random().nextInt(60));
                c.setWaterRequirement(300.0 + new Random().nextInt(400));
                c.setOptimalTemperature(20.0 + new Random().nextInt(10));
                c.setDescription(n + " sample crop added by seeder");
                c.setType("Food");
                c.setYield(1.5 + new Random().nextDouble()*2);
                cropRepository.save(c);
                added++;
            }
        }
        if (added > 0) {
            System.out.println("[SEED] Added " + added + " sample crops");
        }
    }
}

