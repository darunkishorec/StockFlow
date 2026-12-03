package com.stockflow.controller;

import com.stockflow.dto.SaleRequestDto;
import com.stockflow.dto.SaleResponseDto;
import com.stockflow.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleResponseDto> recordSale(@Valid @RequestBody SaleRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saleService.recordSale(request));
    }

    @GetMapping
    public ResponseEntity<List<SaleResponseDto>> getHistory() {
        return ResponseEntity.ok(saleService.getSalesHistory());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        saleService.deleteSale(id);
        return ResponseEntity.noContent().build();
    }
}
