package com.example.demo.service;

import com.example.demo.dto.PurchaseIngestionRequest;
import com.example.demo.model.Purchase;
import com.example.demo.repository.PurchaseRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PurchaseIngestionService {

    private final PurchaseRepository purchaseRepository;

    public PurchaseIngestionService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    public IngestionResult ingest(PurchaseIngestionRequest request) {
        Purchase purchase = request.toPurchase();
        PurchaseRepository.SaveResult result = purchaseRepository.saveIfAbsent(purchase);
        if (!result.created() && !sameDetails(result.purchase(), purchase)) {
            throw new PurchaseConflictException(purchase.storeId(), purchase.purchaseId());
        }
        return new IngestionResult(result.purchase(), result.created());
    }

    public Optional<Purchase> findByStoreIdAndPurchaseId(long storeId, long purchaseId) {
        return purchaseRepository.findByStoreIdAndPurchaseId(storeId, purchaseId);
    }

    public List<Purchase> findByCustomerId(long customerId) {
        return purchaseRepository.findByCustomerId(customerId);
    }

    public BigDecimal totalSpendByCustomerId(long customerId) {
        return purchaseRepository.sumTotalPriceByCustomerId(customerId);
    }

    private boolean sameDetails(Purchase first, Purchase second) {
        return first.storeId() == second.storeId()
                && first.customerId() == second.customerId()
                && first.purchaseId() == second.purchaseId()
                && first.quantity() == second.quantity()
                && first.totalPrice().compareTo(second.totalPrice()) == 0;
    }

    public record IngestionResult(Purchase purchase, boolean created) {
    }
}
