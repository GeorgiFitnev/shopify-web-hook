package com.example.demo.controller;

import com.example.demo.dto.PurchaseIngestionRequest;
import com.example.demo.model.Purchase;
import com.example.demo.service.PurchaseIngestionService;
import com.example.demo.service.PurchaseIngestionService.IngestionResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks/purchases")
public class PurchaseController {

    private final PurchaseIngestionService purchaseIngestionService;

    public PurchaseController(PurchaseIngestionService purchaseIngestionService) {
        this.purchaseIngestionService = purchaseIngestionService;
    }

    @PostMapping
    public ResponseEntity<Purchase> ingest(@Valid @RequestBody PurchaseIngestionRequest request) {
        IngestionResult result = purchaseIngestionService.ingest(request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.purchase());
    }
}
