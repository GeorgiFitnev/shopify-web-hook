package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record CustomerTotalSpendResponse(
        @JsonProperty("customer_id") long customerId,
        @JsonProperty("total_spent") BigDecimal totalSpent) {
}
