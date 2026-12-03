package com.stockflow.service;

import com.stockflow.dto.ProductDto;
import com.stockflow.dto.SupplierDetailDto;
import com.stockflow.dto.SupplierDto;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private SupplierService supplierService;

    private Supplier supplier;
    private Product product;

    @BeforeEach
    void setUp() {
        supplier = Supplier.builder()
                .id(1L)
                .name("Fresh Foods Ltd")
                .contactPhone("555-0100")
                .email("orders@freshfoods.com")
                .address("123 Market St")
                .build();

        product = Product.builder()
                .id(1L)
                .name("Milk")
                .sku("MILK-001")
                .price(new BigDecimal("2.50"))
                .stockQuantity(10)
                .supplier(supplier)
                .build();
    }

    @Test
    void create_savesSupplierSuccessfully() {
        SupplierDto dto = SupplierDto.builder()
                .name("Fresh Foods Ltd")
                .contactPhone("555-0100")
                .email("orders@freshfoods.com")
                .address("123 Market St")
                .build();

        when(supplierRepository.save(any(Supplier.class))).thenAnswer(inv -> {
            Supplier s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        SupplierDto result = supplierService.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Fresh Foods Ltd");
        assertThat(result.getContactPhone()).isEqualTo("555-0100");
        verify(supplierRepository).save(any(Supplier.class));
    }

    @Test
    void listAll_returnsAllSuppliers() {
        when(supplierRepository.findAll()).thenReturn(List.of(supplier));

        List<SupplierDto> results = supplierService.listAll();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Fresh Foods Ltd");
    }

    @Test
    void getByIdWithProducts_returnsSupplierWithProducts() {
        ProductDto productDto = ProductDto.builder()
                .id(1L)
                .name("Milk")
                .sku("MILK-001")
                .price(new BigDecimal("2.50"))
                .build();

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.findBySupplierId(1L)).thenReturn(List.of(product));
        when(productService.toDto(product)).thenReturn(productDto);

        SupplierDetailDto result = supplierService.getByIdWithProducts(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Fresh Foods Ltd");
        assertThat(result.getProducts()).hasSize(1);
        assertThat(result.getProducts().get(0).getName()).isEqualTo("Milk");
    }

    @Test
    void getByIdWithProducts_throwsWhenSupplierNotFound() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> supplierService.getByIdWithProducts(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Supplier not found");
    }

    @Test
    void findSupplierOrThrow_returnsSupplierWhenExists() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        Supplier result = supplierService.findSupplierOrThrow(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void findSupplierOrThrow_throwsWhenNotFound() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> supplierService.findSupplierOrThrow(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Supplier not found");
    }
}
