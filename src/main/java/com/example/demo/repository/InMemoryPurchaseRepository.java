package com.example.demo.repository;

import com.example.demo.model.Purchase;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryPurchaseRepository implements PurchaseRepository {

    private final List<Purchase> purchases = new ArrayList<>();

    @Override
    public synchronized SaveResult saveIfAbsent(Purchase purchase) {
        Optional<Purchase> existing = purchases.stream()
                .filter(saved -> saved.storeId() == purchase.storeId()
                        && saved.purchaseId() == purchase.purchaseId())
                .findFirst();
        if (existing.isPresent()) {
            return new SaveResult(existing.get(), false);
        }

        purchases.add(purchase);
        return new SaveResult(purchase, true);
    }

    @Override
    public synchronized Optional<Purchase> findByStoreIdAndPurchaseId(long storeId, long purchaseId) {
        return purchases.stream()
                .filter(purchase -> purchase.storeId() == storeId
                        && purchase.purchaseId() == purchaseId)
                .findFirst();
    }

    @Override
    public synchronized List<Purchase> findByCustomerId(long customerId) {
        return purchases.stream()
                .filter(purchase -> purchase.customerId() == customerId)
                .toList();
    }

    @Override
    public synchronized BigDecimal sumTotalPriceByCustomerId(long customerId) {
        return purchases.stream()
                .filter(purchase -> purchase.customerId() == customerId)
                .map(Purchase::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
