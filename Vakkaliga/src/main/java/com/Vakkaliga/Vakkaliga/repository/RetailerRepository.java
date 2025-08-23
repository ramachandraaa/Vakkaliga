package com.Vakkaliga.Vakkaliga.repository;

import com.Vakkaliga.Vakkaliga.Retailer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface RetailerRepository extends JpaRepository<Retailer, Long> {
    boolean existsByLicenseNumber(String licenseNumber);

    List<Retailer> findByLicenseNumberIn(Set<String> licenseNumbers);

    List<Retailer> findByBuyingCropId(Long cropId); // new finder
}
