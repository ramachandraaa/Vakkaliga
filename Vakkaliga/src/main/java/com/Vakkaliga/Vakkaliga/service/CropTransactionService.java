package com.Vakkaliga.Vakkaliga.service;

import com.Vakkaliga.Vakkaliga.Crop;
import com.Vakkaliga.Vakkaliga.CropTransaction;
import com.Vakkaliga.Vakkaliga.Farmer;
import com.Vakkaliga.Vakkaliga.Retailer;
import com.Vakkaliga.Vakkaliga.repository.CropRepository;
import com.Vakkaliga.Vakkaliga.repository.CropTransactionRepository;
import com.Vakkaliga.Vakkaliga.repository.FarmerRepository;
import com.Vakkaliga.Vakkaliga.repository.RetailerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CropTransactionService {
    @Autowired
    private CropTransactionRepository cropTransactionRepository;
    @Autowired
    private FarmerRepository farmerRepository;
    @Autowired
    private RetailerRepository retailerRepository;
    @Autowired
    private CropRepository cropRepository;

    @Transactional
    public CropTransaction createTransaction(CropTransaction transaction) {
        // Resolve managed references
        if (transaction.getFarmer() != null && transaction.getFarmer().getId() != null) {
            Farmer farmer = farmerRepository.findById(transaction.getFarmer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found"));
            transaction.setFarmer(farmer);
        } else {
            throw new IllegalArgumentException("Farmer ID is required");
        }
        if (transaction.getRetailer() != null && transaction.getRetailer().getId() != null) {
            Retailer retailer = retailerRepository.findById(transaction.getRetailer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Retailer not found"));
            transaction.setRetailer(retailer);
        } else {
            throw new IllegalArgumentException("Retailer ID is required");
        }
        if (transaction.getCrop() != null && transaction.getCrop().getId() != null) {
            Crop crop = cropRepository.findById(transaction.getCrop().getId())
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));
            transaction.setCrop(crop);
        } else {
            throw new IllegalArgumentException("Crop ID is required");
        }
        transaction.setStatus(CropTransaction.Status.PENDING);
        transaction.setTimestamp(LocalDateTime.now());
        return cropTransactionRepository.save(transaction);
    }

    public Optional<CropTransaction> getTransaction(Long id) {
        return cropTransactionRepository.findById(id);
    }

    public List<CropTransaction> getTransactionsByFarmer(Long farmerId) {
        return cropTransactionRepository.findByFarmerId(farmerId);
    }

    public List<CropTransaction> getTransactionsByRetailer(Long retailerId) {
        return cropTransactionRepository.findByRetailerId(retailerId);
    }

    public List<CropTransaction> getTransactionsByStatus(CropTransaction.Status status) {
        return cropTransactionRepository.findByStatus(status);
    }

    @Transactional
    public CropTransaction updateTransactionStatus(Long transactionId, CropTransaction.Status status) {
        CropTransaction transaction = cropTransactionRepository.findById(transactionId)
            .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        transaction.setStatus(status);

        if (status == CropTransaction.Status.ACCEPTED) {
            Farmer farmer = transaction.getFarmer();
            Retailer retailer = transaction.getRetailer();
            Crop crop = transaction.getCrop();
            if (farmer != null) {
                Farmer persistentFarmer = farmerRepository.findById(farmer.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Farmer not found"));
                persistentFarmer.setSellingCrop(null);
                farmerRepository.save(persistentFarmer);
            }
            if (retailer != null) {
                Retailer persistentRetailer = retailerRepository.findById(retailer.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Retailer not found"));
                persistentRetailer.setBuyingCrop(crop);
                retailerRepository.save(persistentRetailer);
            }
        }
        return cropTransactionRepository.save(transaction);
    }

    public List<CropTransaction> listAllTransactions() {
        return cropTransactionRepository.findAll();
    }
}
