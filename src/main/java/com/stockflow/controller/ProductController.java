package com.stockflow.controller;

import com.stockflow.dto.ErrorResponseDto;
import com.stockflow.dto.ProductDto;
import com.stockflow.dto.StockAdjustmentDto;
import com.stockflow.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Create, read, update, delete products and adjust stock levels")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Create a product")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Product created"),
        @ApiResponse(responseCode = "400", description = "Validation error or SKU already exists",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PostMapping
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(dto));
    }

    @Operation(summary = "Update a product")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product updated"),
        @ApiResponse(responseCode = "404", description = "Product not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> update(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Valid @RequestBody ProductDto dto) {
        return ResponseEntity.ok(productService.update(id, dto));
    }

    @Operation(summary = "Delete a product")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Product deleted"),
        @ApiResponse(responseCode = "404", description = "Product not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Product ID") @PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List products", description = "Returns all products, or filters by name/SKU/category when `search` is provided")
    @ApiResponse(responseCode = "200", description = "Product list")
    @GetMapping
    public ResponseEntity<List<ProductDto>> list(
            @Parameter(description = "Optional search term") @RequestParam(required = false) String search) {
        return ResponseEntity.ok(productService.listAll(search));
    }

    @Operation(summary = "Get a product by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getById(
            @Parameter(description = "Product ID") @PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @Operation(summary = "List low-stock products", description = "Returns products where stock quantity ≤ low-stock threshold")
    @ApiResponse(responseCode = "200", description = "Low-stock product list")
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductDto>> getLowStock() {
        return ResponseEntity.ok(productService.getLowStockProducts());
    }

    @Operation(summary = "Add stock to a product")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Stock added"),
        @ApiResponse(responseCode = "404", description = "Product not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PutMapping("/{id}/stock/add")
    public ResponseEntity<ProductDto> addStock(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Valid @RequestBody StockAdjustmentDto dto) {
        return ResponseEntity.ok(productService.addStock(id, dto.getQuantity()));
    }

    @Operation(summary = "Reduce stock for a product")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Stock reduced"),
        @ApiResponse(responseCode = "409", description = "Insufficient stock",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
        @ApiResponse(responseCode = "404", description = "Product not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    @PutMapping("/{id}/stock/reduce")
    public ResponseEntity<ProductDto> reduceStock(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Valid @RequestBody StockAdjustmentDto dto) {
        return ResponseEntity.ok(productService.reduceStock(id, dto.getQuantity()));
    }
}
