package com.example.demo.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Test
    void retrievesPurchaseByStoreAndPurchaseId() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 321,
                                  "customer_id": 654,
                                  "purchase_id": 930,
                                  "quantity": 1,
                                  "total_price": 12.5
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/purchases/930").param("store_id", "321"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.store_id").value(321))
                .andExpect(jsonPath("$.purchase_id").value(930));

        mockMvc.perform(get("/purchases/930").param("store_id", "322"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/purchases/930"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void retrievesAllPurchasesForCustomerAcrossStores() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 401,
                                  "customer_id": 741,
                                  "purchase_id": 931,
                                  "quantity": 1,
                                  "total_price": 12.5
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 402,
                                  "customer_id": 741,
                                  "purchase_id": 931,
                                  "quantity": 2,
                                  "total_price": 25.0
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 401,
                                  "customer_id": 742,
                                  "purchase_id": 932,
                                  "quantity": 1,
                                  "total_price": 5.0
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/customers/741/purchases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].store_id").value(401))
                .andExpect(jsonPath("$[1].store_id").value(402));
    }

    @Test
    void returnsEmptyListWhenCustomerHasNoPurchases() throws Exception {
        mockMvc.perform(get("/customers/999999/purchases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void calculatesTotalSpendForCustomerAcrossStores() throws Exception {
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 501,
                                  "customer_id": 851,
                                  "purchase_id": 1001,
                                  "quantity": 2,
                                  "total_price": 10.25
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 502,
                                  "customer_id": 851,
                                  "purchase_id": 1001,
                                  "quantity": 1,
                                  "total_price": 4.75
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/webhooks/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "store_id": 501,
                                  "customer_id": 852,
                                  "purchase_id": 1002,
                                  "quantity": 1,
                                  "total_price": 1000.00
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/customers/851/total-spend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer_id").value(851))
                .andExpect(jsonPath("$.total_spent").value(15.0));
    }

    @Test
    void returnsZeroTotalSpendForCustomerWithoutPurchases() throws Exception {
        mockMvc.perform(get("/customers/999998/total-spend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer_id").value(999998))
                .andExpect(jsonPath("$.total_spent").value(0));
    }
}
