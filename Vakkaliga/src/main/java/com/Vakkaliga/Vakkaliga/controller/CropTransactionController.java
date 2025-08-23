package com.Vakkaliga.Vakkaliga.controller;

import com.Vakkaliga.Vakkaliga.CropTransaction;
import com.Vakkaliga.Vakkaliga.service.CropTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
public class CropTransactionController {

    private final CropTransactionService cropTransactionService;

    @Autowired
    public CropTransactionController(CropTransactionService cropTransactionService) {
        this.cropTransactionService = cropTransactionService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CropTransaction> create(@RequestBody CropTransaction transaction) {
        CropTransaction created = cropTransactionService.createTransaction(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CropTransaction> getById(@PathVariable Long id) {
        Optional<CropTransaction> t = cropTransactionService.getTransaction(id);
        return t.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<CropTransaction>> query(
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) Long retailerId,
            @RequestParam(required = false) CropTransaction.Status status) {
        if (farmerId != null) {
            return ResponseEntity.ok(cropTransactionService.getTransactionsByFarmer(farmerId));
        }
        if (retailerId != null) {
            return ResponseEntity.ok(cropTransactionService.getTransactionsByRetailer(retailerId));
        }
        if (status != null) {
            return ResponseEntity.ok(cropTransactionService.getTransactionsByStatus(status));
        }
        return ResponseEntity.ok(cropTransactionService.listAllTransactions());
    }
}
