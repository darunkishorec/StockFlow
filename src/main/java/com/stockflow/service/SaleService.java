package com.stockflow.service;

import com.stockflow.dto.SaleRequestDto;
import com.stockflow.dto.SaleResponseDto;
import com.stockflow.exception.InsufficientStockException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.Product;
import com.stockflow.model.Sale;
import com.stockflow.model.SaleItem;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    @Transactional
    public SaleResponseDto recordSale(SaleRequestDto request) {
        Map<Long, Product> productMap = new HashMap<>();
        Map<Long, Integer> quantityMap = new HashMap<>();

        // Collect all requested products and aggregate duplicate lines
        for (SaleRequestDto.SaleItemRequestDto item : request.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + item.getProductId()));

            quantityMap.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            productMap.putIfAbsent(item.getProductId(), product);
        }

        // Validate stock for every product before touching anything
        for (Map.Entry<Long, Integer> entry : quantityMap.entrySet()) {
            Product product = productMap.get(entry.getKey());
            int requested = entry.getValue();
            if (product.getStockQuantity() < requested) {
                throw new InsufficientStockException(
                        "Insufficient stock for product '" + product.getName() +
                        "'. Available: " + product.getStockQuantity() + ", requested: " + requested);
            }
        }

        Sale sale = Sale.builder()
                .saleDate(LocalDateTime.now())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<SaleItem> saleItems = new ArrayList<>();

        for (SaleRequestDto.SaleItemRequestDto itemRequest : request.getItems()) {
            Product product = productMap.get(itemRequest.getProductId());
            int qty = itemRequest.getQuantity();
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(qty));

            SaleItem saleItem = SaleItem.builder()
                    .product(product)
                    .quantity(qty)
                    .priceAtSale(product.getPrice())
                    .build();
            saleItems.add(saleItem);
            totalAmount = totalAmount.add(lineTotal);

            // Deduct stock atomically within this transaction
            product.setStockQuantity(product.getStockQuantity() - qty);
        }

        sale.setTotalAmount(totalAmount);
        saleItems.forEach(sale::addItem);
        Sale saved = saleRepository.save(sale);
        productRepository.saveAll(productMap.values());

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<SaleResponseDto> getSalesHistory() {
        // Uses join fetch to avoid N+1 on items + product
        return saleRepository.findAllWithItems().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SaleResponseDto getById(Long id) {
        Sale sale = saleRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));
        return toDto(sale);
    }

    @Transactional
    public void deleteSale(Long id) {
        Sale sale = saleRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));

        // Restore stock for every item in this sale
        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        saleRepository.delete(sale);
    }

    SaleResponseDto toDto(Sale sale) {
        List<SaleResponseDto.SaleItemResponseDto> items = sale.getItems().stream()
                .map(item -> SaleResponseDto.SaleItemResponseDto.builder()
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .priceAtSale(item.getPriceAtSale())
                        .build())
                .toList();

        return SaleResponseDto.builder()
                .id(sale.getId())
                .saleDate(sale.getSaleDate())
                .totalAmount(sale.getTotalAmount())
                .items(items)
                .build();
    }
}
