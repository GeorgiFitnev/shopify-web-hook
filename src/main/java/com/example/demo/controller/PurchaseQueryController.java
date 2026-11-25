package com.example.demo.controller;

import com.example.demo.dto.CustomerTotalSpendResponse;
import com.example.demo.model.Purchase;
import com.example.demo.service.PurchaseIngestionService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PurchaseQueryController {

    private final PurchaseIngestionService purchaseIngestionService;

    public PurchaseQueryController(PurchaseIngestionService purchaseIngestionService) {
        this.purchaseIngestionService = purchaseIngestionService;
    }

    @GetMapping("/purchases/{purchaseId}")
    public ResponseEntity<Purchase> getPurchase(
            @PathVariable long purchaseId,
            @RequestParam("store_id") long storeId) {
        return purchaseIngestionService.findByStoreIdAndPurchaseId(storeId, purchaseId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/customers/{customerId}/purchases")
    public List<Purchase> getCustomerPurchases(@PathVariable long customerId) {
        return purchaseIngestionService.findByCustomerId(customerId);
    }

    @GetMapping("/customers/{customerId}/total-spend")
    public CustomerTotalSpendResponse getCustomerTotalSpend(@PathVariable long customerId) {
        return new CustomerTotalSpendResponse(
                customerId,
                purchaseIngestionService.totalSpendByCustomerId(customerId));
    }
}
