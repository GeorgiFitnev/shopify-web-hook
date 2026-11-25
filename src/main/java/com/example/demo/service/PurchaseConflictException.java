package com.example.demo.service;

public class PurchaseConflictException extends RuntimeException {

    public PurchaseConflictException(long storeId, long purchaseId) {
        super("Purchase ID " + purchaseId + " for store ID " + storeId
                + " has already been used with different details");
    }
}
