package com.Vakkaliga.Vakkaliga.repository;

import com.Vakkaliga.Vakkaliga.CropTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CropTransactionRepository extends JpaRepository<CropTransaction, Long> {
    List<CropTransaction> findByFarmerId(Long farmerId);
    List<CropTransaction> findByRetailerId(Long retailerId);
    List<CropTransaction> findByStatus(CropTransaction.Status status);
}

