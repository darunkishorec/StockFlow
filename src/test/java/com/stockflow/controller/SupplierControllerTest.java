package com.stockflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockflow.dto.ProductDto;
import com.stockflow.dto.SupplierDto;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full HTTP-layer tests for SupplierController.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SupplierControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    // ── Unauthenticated ────────────────────────────────────────

    @Test
    void listSuppliers_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isUnauthorized());
    }

    // ── CRUD happy paths ───────────────────────────────────────

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void createSupplier_validPayload_returns201() throws Exception {
        SupplierDto payload = SupplierDto.builder()
                .name("Test Supplier")
                .contactPhone("555-1234")
                .email("test@supplier.com")
                .address("1 Test St")
                .build();

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Test Supplier"))
                .andExpect(jsonPath("$.email").value("test@supplier.com"));
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void createSupplier_missingName_returns400() throws Exception {
        SupplierDto payload = SupplierDto.builder()
                .email("no-name@supplier.com")
                .build();

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void createSupplier_invalidEmail_returns400() throws Exception {
        SupplierDto payload = SupplierDto.builder()
                .name("Bad Email Supplier")
                .email("not-an-email")
                .build();

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void listSuppliers_returnsArray() throws Exception {
        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void getSupplierById_nonExistent_returns404() throws Exception {
        mockMvc.perform(get("/api/suppliers/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void updateSupplier_nonExistent_returns404() throws Exception {
        SupplierDto payload = SupplierDto.builder()
                .name("Ghost Supplier")
                .build();

        mockMvc.perform(put("/api/suppliers/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void deleteSupplier_nonExistent_returns404() throws Exception {
        mockMvc.perform(delete("/api/suppliers/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void deleteSupplier_withLinkedProducts_returns409() throws Exception {
        // Create supplier
        SupplierDto supplierPayload = SupplierDto.builder()
                .name("Linked Supplier")
                .build();

        String supplierResponse = mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(supplierPayload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long supplierId = objectMapper.readTree(supplierResponse).get("id").asLong();

        // Create a product linked to the supplier
        ProductDto productPayload = ProductDto.builder()
                .name("Linked Product")
                .sku("LINK-001")
                .price(new BigDecimal("10.00"))
                .stockQuantity(5)
                .lowStockThreshold(2)
                .supplierId(supplierId)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productPayload)))
                .andExpect(status().isCreated());

        // Deleting the supplier should return 409 Conflict
        mockMvc.perform(delete("/api/suppliers/" + supplierId))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "owner", roles = "OWNER")
    void fullCrudLifecycle_createUpdateDelete() throws Exception {
        // Create
        SupplierDto payload = SupplierDto.builder()
                .name("Lifecycle Supplier")
                .contactPhone("555-9999")
                .email("lifecycle@supplier.com")
                .address("99 Lifecycle Ln")
                .build();

        String createResponse = mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        // Read
        mockMvc.perform(get("/api/suppliers/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lifecycle Supplier"));

        // Update
        payload.setName("Lifecycle Supplier Updated");
        mockMvc.perform(put("/api/suppliers/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lifecycle Supplier Updated"));

        // Delete (no linked products)
        mockMvc.perform(delete("/api/suppliers/" + id))
                .andExpect(status().isNoContent());

        // Confirm gone
        mockMvc.perform(get("/api/suppliers/" + id))
                .andExpect(status().isNotFound());
    }
}
