package com.Vakkaliga.Vakkaliga.controller;

import com.Vakkaliga.Vakkaliga.CropTransaction;
import com.Vakkaliga.Vakkaliga.Retailer;
import com.Vakkaliga.Vakkaliga.service.RetailerService;
import com.Vakkaliga.Vakkaliga.service.CropTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/retailers", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
public class RetailerController {

    private final RetailerService retailerService;
    private final CropTransactionService cropTransactionService;

    @Autowired
    public RetailerController(RetailerService retailerService, CropTransactionService cropTransactionService) {
        this.retailerService = retailerService;
        this.cropTransactionService = cropTransactionService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addRetailer(@RequestBody Retailer retailer) {
        try {
            Retailer savedRetailer = retailerService.saveRetailer(retailer);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedRetailer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping(path = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addMultipleRetailers(@RequestBody List<Retailer> retailers) {
        try {
            if (retailers == null || retailers.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Retailer list cannot be empty");
                return ResponseEntity.badRequest().body(error);
            }
            List<Retailer> savedRetailers = retailerService.saveMultipleRetailers(retailers);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedRetailers);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<Retailer>> getAllRetailers() {
        List<Retailer> retailers = retailerService.getAllRetailers();
        return ResponseEntity.ok(retailers);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getRetailerById(@PathVariable Long id) {
        return retailerService.getRetailerById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Retailer not found with id: " + id);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateRetailer(@PathVariable Long id, @RequestBody Retailer retailer) {
        try {
            Retailer updatedRetailer = retailerService.updateRetailer(id, retailer);
            return ResponseEntity.ok(updatedRetailer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PutMapping(path = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateMultipleRetailers(@RequestBody List<Retailer> retailers) {
        try {
            if (retailers == null || retailers.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Retailer list cannot be empty");
                return ResponseEntity.badRequest().body(error);
            }
            List<Retailer> updatedRetailers = retailerService.updateMultipleRetailers(retailers);
            return ResponseEntity.ok(updatedRetailers);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRetailer(@PathVariable Long id) {
        try {
            retailerService.deleteRetailer(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PostMapping("/{retailerId}/buy-crop")
    public ResponseEntity<?> buyCrop(@PathVariable Long retailerId, @RequestBody com.Vakkaliga.Vakkaliga.Crop crop) {
        try {
            Retailer updatedRetailer = retailerService.buyCrop(retailerId, crop);
            return ResponseEntity.ok(updatedRetailer);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/transaction/{transactionId}/accept")
    public ResponseEntity<?> acceptCropTransaction(@PathVariable Long transactionId) {
        try {
            CropTransaction updated = cropTransactionService.updateTransactionStatus(transactionId, com.Vakkaliga.Vakkaliga.CropTransaction.Status.ACCEPTED);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/transaction/{transactionId}/reject")
    public ResponseEntity<?> rejectCropTransaction(@PathVariable Long transactionId) {
        try {
            CropTransaction updated = cropTransactionService.updateTransactionStatus(transactionId, com.Vakkaliga.Vakkaliga.CropTransaction.Status.REJECTED);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
