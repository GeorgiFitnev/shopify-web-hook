package com.example.demo.dto;

import com.example.demo.model.Purchase;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PurchaseIngestionRequest(
        @JsonProperty("store_id")
        @NotNull
        @Positive
        Long storeId,
        @JsonProperty("customer_id")
        @NotNull
        @Positive
        Long customerId,
        @JsonProperty("purchase_id")
        @NotNull
        @Positive
        Long purchaseId,
        @JsonProperty("quantity")
        @NotNull
        @Positive
        Integer quantity,
        @JsonProperty("total_price")
        @NotNull
        @DecimalMin("0.0")
        BigDecimal totalPrice) {

    public Purchase toPurchase() {
        return new Purchase(storeId, customerId, purchaseId, quantity, totalPrice);
    }
}
