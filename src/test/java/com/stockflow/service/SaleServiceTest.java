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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private SaleService saleService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Milk")
                .sku("MILK-001")
                .price(new BigDecimal("2.50"))
                .stockQuantity(10)
                .lowStockThreshold(5)
                .build();
    }

    @Test
    void recordSale_reducesStockAndPersistsSale() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(saleRepository.save(any(Sale.class))).thenAnswer(inv -> {
            Sale sale = inv.getArgument(0);
            sale.setId(100L);
            return sale;
        });

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(SaleRequestDto.SaleItemRequestDto.builder()
                        .productId(1L)
                        .quantity(3)
                        .build()))
                .build();

        var response = saleService.recordSale(request);

        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("7.50"));
        assertThat(product.getStockQuantity()).isEqualTo(7);

        ArgumentCaptor<Sale> saleCaptor = ArgumentCaptor.forClass(Sale.class);
        verify(saleRepository).save(saleCaptor.capture());
        assertThat(saleCaptor.getValue().getItems()).hasSize(1);
        verify(productRepository).saveAll(any());
    }

    @Test
    void recordSale_rejectsWhenInsufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(SaleRequestDto.SaleItemRequestDto.builder()
                        .productId(1L)
                        .quantity(15)
                        .build()))
                .build();

        assertThatThrownBy(() -> saleService.recordSale(request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

        verify(saleRepository, never()).save(any());
    }

    @Test
    void recordSale_rejectsWhenProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(SaleRequestDto.SaleItemRequestDto.builder()
                        .productId(99L)
                        .quantity(1)
                        .build()))
                .build();

        assertThatThrownBy(() -> saleService.recordSale(request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(saleRepository, never()).save(any());
    }

    @Test
    void recordSale_aggregatesDuplicateProductLines() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        SaleRequestDto request = SaleRequestDto.builder()
                .items(List.of(
                        SaleRequestDto.SaleItemRequestDto.builder().productId(1L).quantity(6).build(),
                        SaleRequestDto.SaleItemRequestDto.builder().productId(1L).quantity(5).build()
                ))
                .build();

        assertThatThrownBy(() -> saleService.recordSale(request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("requested: 11");
    }

    @Test
    void getById_returnsSaleWhenExists() {
        Sale sale = Sale.builder()
                .id(1L)
                .saleDate(LocalDateTime.now())
                .totalAmount(new BigDecimal("5.00"))
                .items(new ArrayList<>())
                .build();

        when(saleRepository.findByIdWithItems(1L)).thenReturn(Optional.of(sale));

        SaleResponseDto result = saleService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getById_throwsWhenSaleNotFound() {
        when(saleRepository.findByIdWithItems(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Sale not found");
    }

    @Test
    void deleteSale_restoresStockAndDeletesSale() {
        Product p = Product.builder()
                .id(1L)
                .name("Milk")
                .price(new BigDecimal("2.50"))
                .stockQuantity(7)
                .build();

        SaleItem item = SaleItem.builder()
                .id(1L)
                .product(p)
                .quantity(3)
                .priceAtSale(new BigDecimal("2.50"))
                .build();

        Sale sale = Sale.builder()
                .id(1L)
                .saleDate(LocalDateTime.now())
                .totalAmount(new BigDecimal("7.50"))
                .items(new ArrayList<>(List.of(item)))
                .build();
        item.setSale(sale);

        when(saleRepository.findByIdWithItems(1L)).thenReturn(Optional.of(sale));

        saleService.deleteSale(1L);

        // Stock must be restored: 7 + 3 = 10
        assertThat(p.getStockQuantity()).isEqualTo(10);
        verify(productRepository).save(p);
        verify(saleRepository).delete(sale);
    }

    @Test
    void deleteSale_throwsWhenSaleNotFound() {
        when(saleRepository.findByIdWithItems(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.deleteSale(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Sale not found");

        verify(saleRepository, never()).delete(any());
    }
}
