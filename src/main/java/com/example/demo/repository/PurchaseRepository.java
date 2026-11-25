package com.example.demo.repository;

import com.example.demo.model.Purchase;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PurchaseRepository {

    SaveResult saveIfAbsent(Purchase purchase);

    Optional<Purchase> findByStoreIdAndPurchaseId(long storeId, long purchaseId);

    List<Purchase> findByCustomerId(long customerId);

    BigDecimal sumTotalPriceByCustomerId(long customerId);

    record SaveResult(Purchase purchase, boolean created) {
    }
}
