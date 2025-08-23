package com.Vakkaliga.Vakkaliga.service;

import com.Vakkaliga.Vakkaliga.Crop;
import com.Vakkaliga.Vakkaliga.Retailer;
import com.Vakkaliga.Vakkaliga.repository.RetailerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RetailerService {
    private final RetailerRepository retailerRepository;

    @Autowired
    public RetailerService(RetailerRepository retailerRepository) {
        this.retailerRepository = retailerRepository;
    }

    @Transactional
    public Retailer saveRetailer(Retailer retailer) {
        if (retailer.getLicenseNumber() != null &&
            retailerRepository.existsByLicenseNumber(retailer.getLicenseNumber())) {
            throw new IllegalArgumentException("A retailer with this license number already exists");
        }
        return retailerRepository.save(retailer);
    }

    public List<Retailer> getAllRetailers() {
        return retailerRepository.findAll();
    }

    public Optional<Retailer> getRetailerById(Long id) {
        return retailerRepository.findById(id);
    }

    @Transactional
    public Retailer updateRetailer(Long id, Retailer retailerDetails) {
        Retailer retailer = retailerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Retailer not found with id: " + id));

        retailer.setBusinessName(retailerDetails.getBusinessName());
        retailer.setContactPerson(retailerDetails.getContactPerson());
        retailer.setPhoneNumber(retailerDetails.getPhoneNumber());
        retailer.setEmail(retailerDetails.getEmail());
        retailer.setAddress(retailerDetails.getAddress());
        retailer.setBusinessType(retailerDetails.getBusinessType());
        retailer.setPaymentTerms(retailerDetails.getPaymentTerms());
        retailer.setCreditLimit(retailerDetails.getCreditLimit());

        return retailerRepository.save(retailer);
    }

    @Transactional
    public void deleteRetailer(Long id) {
        if (!retailerRepository.existsById(id)) {
            throw new IllegalArgumentException("Retailer not found with id: " + id);
        }
        retailerRepository.deleteById(id);
    }

    @Transactional
    public List<Retailer> saveMultipleRetailers(List<Retailer> retailers) {
        // Validate for duplicate license numbers in the input list
        Set<String> licenseNumbersInRequest = retailers.stream()
            .map(Retailer::getLicenseNumber)
            .filter(license -> license != null)
            .collect(Collectors.toSet());

        if (licenseNumbersInRequest.size() < retailers.stream()
            .filter(r -> r.getLicenseNumber() != null).count()) {
            throw new IllegalArgumentException("Duplicate license numbers found in the input list");
        }

        // Check for existing license numbers in database
        List<String> existingLicenses = retailerRepository.findByLicenseNumberIn(licenseNumbersInRequest)
            .stream()
            .map(Retailer::getLicenseNumber)
            .collect(Collectors.toList());

        if (!existingLicenses.isEmpty()) {
            throw new IllegalArgumentException("Some retailers with license numbers already exist: "
                + String.join(", ", existingLicenses));
        }

        return retailerRepository.saveAll(retailers);
    }

    @Transactional
    public List<Retailer> updateMultipleRetailers(List<Retailer> retailers) {
        List<Retailer> updatedRetailers = new ArrayList<>();

        for (Retailer retailerDetails : retailers) {
            if (retailerDetails.getId() == null) {
                throw new IllegalArgumentException("Retailer ID must be provided for update operation");
            }

            Retailer existingRetailer = retailerRepository.findById(retailerDetails.getId())
                .orElseThrow(() -> new IllegalArgumentException("Retailer not found with id: " + retailerDetails.getId()));

            // Update the existing retailer with new details
            existingRetailer.setBusinessName(retailerDetails.getBusinessName());
            existingRetailer.setContactPerson(retailerDetails.getContactPerson());
            existingRetailer.setPhoneNumber(retailerDetails.getPhoneNumber());
            existingRetailer.setEmail(retailerDetails.getEmail());
            existingRetailer.setAddress(retailerDetails.getAddress());
            existingRetailer.setBusinessType(retailerDetails.getBusinessType());
            existingRetailer.setPaymentTerms(retailerDetails.getPaymentTerms());
            existingRetailer.setCreditLimit(retailerDetails.getCreditLimit());

            updatedRetailers.add(existingRetailer);
        }

        return retailerRepository.saveAll(updatedRetailers);
    }

    @Transactional
    public Retailer buyCrop(Long retailerId, Crop crop) {
        Retailer retailer = retailerRepository.findById(retailerId)
            .orElseThrow(() -> new IllegalArgumentException("Retailer not found with id: " + retailerId));
        retailer.setBuyingCrop(crop);
        return retailerRepository.save(retailer);
    }
}
