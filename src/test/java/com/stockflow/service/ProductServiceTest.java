package com.stockflow.service;

import com.stockflow.dto.ProductDto;
import com.stockflow.exception.BadRequestException;
import com.stockflow.exception.InsufficientStockException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.Product;
import com.stockflow.model.Supplier;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private ProductService productService;

    private Supplier supplier;
    private Product product;

    @BeforeEach
    void setUp() {
        supplier = Supplier.builder()
                .id(1L)
                .name("Fresh Foods Ltd")
                .build();

        product = Product.builder()
                .id(1L)
                .name("Milk")
                .sku("MILK-001")
                .category("Dairy")
                .price(new BigDecimal("2.50"))
                .stockQuantity(10)
                .lowStockThreshold(5)
                .supplier(supplier)
                .build();
    }

    @Test
    void create_savesProductSuccessfully() {
        ProductDto dto = ProductDto.builder()
                .name("Milk")
                .sku("MILK-001")
                .category("Dairy")
                .price(new BigDecimal("2.50"))
                .stockQuantity(10)
                .lowStockThreshold(5)
                .supplierId(1L)
                .build();

        when(productRepository.findBySku("MILK-001")).thenReturn(Optional.empty());
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        ProductDto result = productService.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Milk");
        assertThat(result.getSku()).isEqualTo("MILK-001");
        assertThat(result.getSupplierName()).isEqualTo("Fresh Foods Ltd");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_rejectsWhenSkuAlreadyExists() {
        ProductDto dto = ProductDto.builder()
                .name("Milk")
                .sku("MILK-001")
                .price(new BigDecimal("2.50"))
                .build();

        when(productRepository.findBySku("MILK-001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.create(dto))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SKU already exists");

        verify(productRepository, never()).save(any());
    }

    @Test
    void create_rejectsWhenSupplierNotFound() {
        ProductDto dto = ProductDto.builder()
                .name("Milk")
                .sku("MILK-001")
                .price(new BigDecimal("2.50"))
                .supplierId(99L)
                .build();

        when(productRepository.findBySku("MILK-001")).thenReturn(Optional.empty());
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Supplier not found");
    }

    @Test
    void update_updatesProductSuccessfully() {
        ProductDto dto = ProductDto.builder()
                .name("Whole Milk")
                .sku("MILK-001")
                .category("Dairy")
                .price(new BigDecimal("3.00"))
                .stockQuantity(15)
                .lowStockThreshold(8)
                .supplierId(1L)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.findBySku("MILK-001")).thenReturn(Optional.of(product));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductDto result = productService.update(1L, dto);

        assertThat(result).isNotNull();
        assertThat(product.getName()).isEqualTo("Whole Milk");
        assertThat(product.getPrice()).isEqualByComparingTo(new BigDecimal("3.00"));
        assertThat(product.getStockQuantity()).isEqualTo(15);
    }

    @Test
    void delete_deletesProductWhenExists() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.delete(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void delete_throwsWhenProductNotFound() {
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void getById_returnsProductWhenExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDto result = productService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Milk");
    }

    @Test
    void getById_throwsWhenProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listAll_returnsAllProductsWhenNoSearch() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<ProductDto> results = productService.listAll(null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Milk");
    }

    @Test
    void listAll_performsSearchWhenProvided() {
        when(productRepository.search("Milk")).thenReturn(List.of(product));

        List<ProductDto> results = productService.listAll("Milk");

        assertThat(results).hasSize(1);
        verify(productRepository).search("Milk");
    }

    @Test
    void getLowStockProducts_returnsLowStockItems() {
        Product lowStockProduct = Product.builder()
                .id(2L)
                .name("Eggs")
                .stockQuantity(3)
                .lowStockThreshold(5)
                .price(new BigDecimal("4.00"))
                .sku("EGG-001")
                .build();

        when(productRepository.findLowStockProducts()).thenReturn(List.of(lowStockProduct));

        List<ProductDto> results = productService.getLowStockProducts();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Eggs");
    }

    @Test
    void addStock_increasesStockQuantity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        int originalStock = product.getStockQuantity();
        ProductDto result = productService.addStock(1L, 5);

        assertThat(product.getStockQuantity()).isEqualTo(originalStock + 5);
    }

    @Test
    void reduceStock_decreasesStockQuantity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        int originalStock = product.getStockQuantity();
        ProductDto result = productService.reduceStock(1L, 3);

        assertThat(product.getStockQuantity()).isEqualTo(originalStock - 3);
    }

    @Test
    void reduceStock_throwsWhenInsufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.reduceStock(1L, 20))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

        verify(productRepository, never()).save(any());
    }
}
