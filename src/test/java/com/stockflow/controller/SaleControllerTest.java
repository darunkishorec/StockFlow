package com.stockflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.dto.ProductDto;
import com.stockflow.dto.SaleRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full HTTP-layer tests for SaleController.
 * Covers recording a sale, stock deduction, 409 on insufficient stock,
 * sale deletion with stock restore, and 404 for unknown IDs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SaleControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    // ── Unauthenticated ────────────────────────────────────────

    @Test
    void getSales_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isUnauthorized());
    }

    // ── Helpers ────────────────────────────────────────────────

    private Long createProduct(String sku, int stock) throws Exception {
        ProductDto payload = ProductDto.builder()
                .name("Product " + sku)
                .sku(sku)
                .price(new BigDecimal("50.00"))
                .stockQuantity(stock)
                .lowStockThreshold(5)
                .build();

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    // ── Happy path ─────────────────────────────────────────────

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void recordSale_validRequest_returns201AndDeductsStock() throws Exception {
        Long productId = createProduct("SALE-TEST-001", 20);

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(
                        SaleRequestDto.SaleItemRequestDto.builder()
                                .productId(productId)
                                .quantity(3)
                                .build()
                ))
                .build();

        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.totalAmount").value(150.00))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].quantity").value(3));

        // Confirm stock was deducted: 20 - 3 = 17
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(17));
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void recordSale_multipleItems_calculatesTotalCorrectly() throws Exception {
        Long p1 = createProduct("SALE-MULTI-001", 10);
        Long p2 = createProduct("SALE-MULTI-002", 10);

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(
                        SaleRequestDto.SaleItemRequestDto.builder().productId(p1).quantity(2).build(),
                        SaleRequestDto.SaleItemRequestDto.builder().productId(p2).quantity(1).build()
                ))
                .build();

        // 2 × ₹50 + 1 × ₹50 = ₹150
        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(150.00))
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void getSalesHistory_returnsArray() throws Exception {
        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ── Validation & error paths ───────────────────────────────

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void recordSale_emptyItems_returns400() throws Exception {
        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of())
                .build();

        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void recordSale_unknownProduct_returns404() throws Exception {
        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(
                        SaleRequestDto.SaleItemRequestDto.builder()
                                .productId(999999L)
                                .quantity(1)
                                .build()
                ))
                .build();

        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void recordSale_insufficientStock_returns409() throws Exception {
        Long productId = createProduct("SALE-LOW-001", 2);

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(
                        SaleRequestDto.SaleItemRequestDto.builder()
                                .productId(productId)
                                .quantity(10) // more than available
                                .build()
                ))
                .build();

        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void getSaleById_nonExistent_returns404() throws Exception {
        mockMvc.perform(get("/api/sales/999999"))
                .andExpect(status().isNotFound());
    }

    // ── Delete with stock restore ──────────────────────────────

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void deleteSale_restoresStock() throws Exception {
        Long productId = createProduct("SALE-DEL-001", 20);

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(
                        SaleRequestDto.SaleItemRequestDto.builder()
                                .productId(productId)
                                .quantity(5)
                                .build()
                ))
                .build();

        String saleResponse = mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long saleId = objectMapper.readTree(saleResponse).get("id").asLong();

        // Stock should be 15 after the sale
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(15));

        // Delete the sale
        mockMvc.perform(delete("/api/sales/" + saleId))
                .andExpect(status().isNoContent());

        // Stock should be restored to 20
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(20));
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void deleteSale_nonExistent_returns404() throws Exception {
        mockMvc.perform(delete("/api/sales/999999"))
                .andExpect(status().isNotFound());
    }
}
