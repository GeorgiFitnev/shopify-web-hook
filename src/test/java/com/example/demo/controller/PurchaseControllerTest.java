package com.example.demo.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.demo.model.Purchase;
import com.example.demo.repository.PurchaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PurchaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Test
    void acceptsAndStoresPurchase() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 123,
                                  "customer_id": 345,
                                  "purchase_id": 909,
                                  "quantity": 2,
                                  "total_price": 7.5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.store_id").value(123))
                .andExpect(jsonPath("$.customer_id").value(345))
                .andExpect(jsonPath("$.purchase_id").value(909))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.total_price").value(7.5));

        Purchase stored = purchaseRepository.findByStoreIdAndPurchaseId(123, 909).orElseThrow();
        assertEquals(123, stored.storeId());
    }

    @Test
    void acceptsSamePurchaseIdForDifferentStore() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 124,
                                  "customer_id": 345,
                                  "purchase_id": 909,
                                  "quantity": 2,
                                  "total_price": 7.5
                                }
                                """))
                .andExpect(status().isCreated());

        assertTrue(purchaseRepository.findByStoreIdAndPurchaseId(124, 909).isPresent());
    }

    @Test
    void returnsExistingPurchaseForIdenticalRetry() throws Exception {
        String purchase = """
                {
                  "store_id": 123,
                  "customer_id": 345,
                  "purchase_id": 910,
                  "quantity": 2,
                  "total_price": 7.50
                }
                """;

        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(purchase))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(purchase))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.purchase_id").value(910));
    }

    @Test
    void rejectsConflictingPurchaseWithSameId() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 123,
                                  "customer_id": 345,
                                  "purchase_id": 911,
                                  "quantity": 2,
                                  "total_price": 7.5
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 123,
                                  "customer_id": 345,
                                  "purchase_id": 911,
                                  "quantity": 3,
                                  "total_price": 7.5
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertEquals(2, purchaseRepository.findByStoreIdAndPurchaseId(123, 911)
                .orElseThrow().quantity());
    }

    @Test
    void rejectsInvalidPurchaseWithoutStoringIt() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 0,
                                  "customer_id": 345,
                                  "purchase_id": 912,
                                  "quantity": 2,
                                  "total_price": 7.5
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertTrue(purchaseRepository.findByStoreIdAndPurchaseId(0, 912).isEmpty());
    }
}
