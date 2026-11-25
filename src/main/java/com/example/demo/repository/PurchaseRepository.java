package com.example.demo.repository;

import com.example.demo.model.Purchase;
import java.util.Optional;

public interface PurchaseRepository {

    SaveResult saveIfAbsent(Purchase purchase);

    Optional<Purchase> findByStoreIdAndPurchaseId(long storeId, long purchaseId);

    record SaveResult(Purchase purchase, boolean created) {
    }
}
