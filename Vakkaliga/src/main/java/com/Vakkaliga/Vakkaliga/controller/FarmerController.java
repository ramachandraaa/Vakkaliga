package com.Vakkaliga.Vakkaliga.controller;

import com.Vakkaliga.Vakkaliga.Crop;
import com.Vakkaliga.Vakkaliga.CropTransaction;
import com.Vakkaliga.Vakkaliga.Farmer;
import com.Vakkaliga.Vakkaliga.Retailer;
import com.Vakkaliga.Vakkaliga.service.FarmerService;
import com.Vakkaliga.Vakkaliga.service.CropTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/farmers", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
public class FarmerController {
    private final FarmerService farmerService;
    private final CropTransactionService cropTransactionService;

    @Autowired
    public FarmerController(FarmerService farmerService, CropTransactionService cropTransactionService) {
        this.farmerService = farmerService;
        this.cropTransactionService = cropTransactionService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addFarmer(@RequestBody Farmer farmer) {
        try {
            Farmer savedFarmer = farmerService.saveFarmer(farmer);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedFarmer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginFarmer(@RequestBody Map<String,String> payload) {
        String fid = payload.get("fid");
        String password = payload.get("password");
        if (fid == null || password == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "fid and password required");
            return ResponseEntity.badRequest().body(error);
        }
        try {
            Farmer farmer = farmerService.authenticate(fid, password);
            return ResponseEntity.ok(farmer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @GetMapping("/fid/{fid}")
    public ResponseEntity<?> getFarmerByFID(@PathVariable String fid) {
        Optional<Farmer> opt = farmerService.getFarmerByFID(fid);
        if (opt.isPresent()) {
            return ResponseEntity.ok(opt.get());
        }
        Map<String, String> error = new HashMap<>();
        error.put("error", "Farmer not found with FID: " + fid);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @PostMapping(path = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addMultipleFarmers(@RequestBody List<Farmer> farmers) {
        try {
            if (farmers == null || farmers.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Farmer list cannot be empty");
                return ResponseEntity.badRequest().body(error);
            }
            List<Farmer> savedFarmers = farmerService.saveMultipleFarmers(farmers);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedFarmers);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error processing farmers: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<Farmer>> getAllFarmers() {
        List<Farmer> farmers = farmerService.getAllFarmers();
        return ResponseEntity.ok(farmers);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getFarmerById(@PathVariable Long id) {
        Optional<Farmer> opt = farmerService.getFarmerById(id);
        if (opt.isPresent()) {
            return ResponseEntity.ok(opt.get());
        }
        Map<String, String> error = new HashMap<>();
        error.put("error", "Farmer not found with id: " + id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateFarmer(@PathVariable Long id, @RequestBody Farmer farmer) {
        try {
            Farmer updatedFarmer = farmerService.updateFarmer(id, farmer);
            return ResponseEntity.ok(updatedFarmer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PutMapping(path = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateMultipleFarmers(@RequestBody List<Farmer> farmers) {
        try {
            if (farmers == null || farmers.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Farmer list cannot be empty");
                return ResponseEntity.badRequest().body(error);
            }
            List<Farmer> updatedFarmers = farmerService.updateMultipleFarmers(farmers);
            return ResponseEntity.ok(updatedFarmers);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFarmer(@PathVariable Long id) {
        try {
            farmerService.deleteFarmer(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PostMapping("/{farmerId}/sell-crop")
    public ResponseEntity<?> sellCrop(@PathVariable Long farmerId, @RequestBody com.Vakkaliga.Vakkaliga.Crop crop) {
        try {
            Farmer updatedFarmer = farmerService.sellCrop(farmerId, crop);
            return ResponseEntity.ok(updatedFarmer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{farmerId}/request-sell-crop")
    public ResponseEntity<?> requestSellCrop(
            @PathVariable Long farmerId,
            @RequestParam Long retailerId,
            @RequestParam Long cropId) {
        try {
            CropTransaction transaction = new CropTransaction();
            Farmer farmer = new Farmer(); farmer.setId(farmerId);
            Retailer retailer = new Retailer(); retailer.setId(retailerId);
            Crop crop = new Crop(); crop.setId(cropId);
            transaction.setFarmer(farmer);
            transaction.setRetailer(retailer);
            transaction.setCrop(crop);
            CropTransaction created = cropTransactionService.createTransaction(transaction);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{farmerId}/buyers")
    public ResponseEntity<?> listBuyers(@PathVariable Long farmerId) {
        try {
            List<Retailer> buyers = farmerService.listPotentialBuyers(farmerId);
            return ResponseEntity.ok(buyers);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Farmer farmer) {
        try {
            Farmer createdOrUpdated = farmerService.registerOrSetInitialPassword(farmer);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrUpdated);
        } catch (IllegalArgumentException e) {
            Map<String,String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{farmerId}/current-crop")
    public ResponseEntity<?> setCurrentCrop(@PathVariable Long farmerId, @RequestBody Map<String,Object> body) {
        try {
            Object cropIdObj = body.get("cropId");
            Object landSizeObj = body.get("landSize");
            if (cropIdObj == null || landSizeObj == null) {
                Map<String,String> err = new HashMap<>();
                err.put("error","cropId and landSize are required");
                return ResponseEntity.badRequest().body(err);
            }
            Long cropId = Long.valueOf(cropIdObj.toString());
            double landSize = Double.parseDouble(landSizeObj.toString());
            Farmer updated = farmerService.updateCurrentCropAndLandSize(farmerId, cropId, landSize);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String,String> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception e) {
            Map<String,String> err = new HashMap<>();
            err.put("error", "Unexpected error: "+e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
        }
    }
}
