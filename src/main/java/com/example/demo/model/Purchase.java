package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record Purchase(
        @JsonProperty("store_id")
        long storeId,
        @JsonProperty("customer_id")
        long customerId,
        @JsonProperty("purchase_id")
        long purchaseId,
        @JsonProperty("quantity")
        int quantity,
        @JsonProperty("total_price")
        BigDecimal totalPrice) {
}
