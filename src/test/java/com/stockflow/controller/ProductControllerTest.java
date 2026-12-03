package com.stockflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.dto.ProductDto;
import com.stockflow.dto.StockAdjustmentDto;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full HTTP-layer tests for ProductController.
 * Uses H2 in-memory DB (test profile) and MockMvc — no real network required.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    // ── Health (no auth) ──────────────────────────────────────

    @Test
    void health_returnsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    // ── Unauthenticated access ─────────────────────────────────

    @Test
    void listProducts_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    // ── CRUD happy paths ───────────────────────────────────────

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void createProduct_validPayload_returns201AndBody() throws Exception {
        ProductDto payload = ProductDto.builder()
                .name("Test Milk")
                .sku("TEST-MILK-001")
                .category("Dairy")
                .price(new BigDecimal("60.00"))
                .stockQuantity(50)
                .lowStockThreshold(10)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Test Milk"))
                .andExpect(jsonPath("$.sku").value("TEST-MILK-001"))
                .andExpect(jsonPath("$.price").value(60.00));
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void createProduct_missingName_returns400() throws Exception {
        ProductDto payload = ProductDto.builder()
                .sku("BAD-001")
                .price(new BigDecimal("10.00"))
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void createProduct_duplicateSku_returns400() throws Exception {
        ProductDto payload = ProductDto.builder()
                .name("Product A")
                .sku("DUPE-001")
                .price(new BigDecimal("10.00"))
                .stockQuantity(5)
                .lowStockThreshold(2)
                .build();

        // First creation succeeds
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated());

        // Second creation with same SKU should fail
        payload.setName("Product B");
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void listProducts_returnsArray() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void getProductById_nonExistent_returns404() throws Exception {
        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void updateProduct_nonExistent_returns404() throws Exception {
        ProductDto payload = ProductDto.builder()
                .name("Updated")
                .sku("UPD-001")
                .price(new BigDecimal("20.00"))
                .stockQuantity(10)
                .lowStockThreshold(3)
                .build();

        mockMvc.perform(put("/api/products/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void deleteProduct_nonExistent_returns404() throws Exception {
        mockMvc.perform(delete("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void fullCrudLifecycle_createUpdateDelete() throws Exception {
        // Create
        ProductDto payload = ProductDto.builder()
                .name("Lifecycle Product")
                .sku("LIFE-001")
                .category("Snacks")
                .price(new BigDecimal("25.00"))
                .stockQuantity(30)
                .lowStockThreshold(5)
                .build();

        String createResponse = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        // Update
        payload.setName("Lifecycle Product Updated");
        payload.setPrice(new BigDecimal("30.00"));
        mockMvc.perform(put("/api/products/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lifecycle Product Updated"))
                .andExpect(jsonPath("$.price").value(30.00));

        // Delete
        mockMvc.perform(delete("/api/products/" + id))
                .andExpect(status().isNoContent());

        // Confirm gone
        mockMvc.perform(get("/api/products/" + id))
                .andExpect(status().isNotFound());
    }

    // ── Stock adjustment ───────────────────────────────────────

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void addStock_increasesQuantity() throws Exception {
        // Create a product first
        ProductDto payload = ProductDto.builder()
                .name("Stock Test Product")
                .sku("STCK-001")
                .price(new BigDecimal("10.00"))
                .stockQuantity(20)
                .lowStockThreshold(5)
                .build();

        String createResponse = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        StockAdjustmentDto adjustment = new StockAdjustmentDto(10);
        mockMvc.perform(put("/api/products/" + id + "/stock/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adjustment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(30));
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void reduceStock_insufficientStock_returns409() throws Exception {
        // Create a product with low stock
        ProductDto payload = ProductDto.builder()
                .name("Low Stock Product")
                .sku("LOWSTK-001")
                .price(new BigDecimal("10.00"))
                .stockQuantity(2)
                .lowStockThreshold(5)
                .build();

        String createResponse = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        StockAdjustmentDto adjustment = new StockAdjustmentDto(10); // more than available
        mockMvc.perform(put("/api/products/" + id + "/stock/reduce")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adjustment)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void getLowStockProducts_returnsArray() throws Exception {
        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void searchProducts_byName_filtersResults() throws Exception {
        // Create a uniquely named product
        ProductDto payload = ProductDto.builder()
                .name("UniqueSearchProduct")
                .sku("SRCH-001")
                .price(new BigDecimal("10.00"))
                .stockQuantity(10)
                .lowStockThreshold(2)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/products").param("search", "UniqueSearchProduct"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name").value("UniqueSearchProduct"));
    }
}
