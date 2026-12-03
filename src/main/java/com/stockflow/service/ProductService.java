package com.stockflow.service;

import com.stockflow.dto.ProductDto;
import com.stockflow.exception.BadRequestException;
import com.stockflow.exception.InsufficientStockException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.Product;
import com.stockflow.model.Supplier;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    @Transactional
    public ProductDto create(ProductDto dto) {
        if (productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new BadRequestException("SKU already exists: " + dto.getSku());
        }

        Product product = Product.builder()
                .name(dto.getName())
                .sku(dto.getSku())
                .category(dto.getCategory())
                .price(dto.getPrice())
                .stockQuantity(dto.getStockQuantity() != null ? dto.getStockQuantity() : 0)
                .lowStockThreshold(dto.getLowStockThreshold() != null ? dto.getLowStockThreshold() : 10)
                .supplier(resolveSupplier(dto.getSupplierId()))
                .build();

        return toDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product product = findProductOrThrow(id);

        productRepository.findBySku(dto.getSku())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("SKU already exists: " + dto.getSku());
                });

        product.setName(dto.getName());
        product.setSku(dto.getSku());
        product.setCategory(dto.getCategory());
        product.setPrice(dto.getPrice());
        if (dto.getStockQuantity() != null) {
            product.setStockQuantity(dto.getStockQuantity());
        }
        if (dto.getLowStockThreshold() != null) {
            product.setLowStockThreshold(dto.getLowStockThreshold());
        }
        product.setSupplier(resolveSupplier(dto.getSupplierId()));

        return toDto(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        return toDto(findProductOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listAll(String search) {
        List<Product> products = (search == null || search.isBlank())
                ? productRepository.findAll()
                : productRepository.search(search.trim());
        return products.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getLowStockProducts() {
        return productRepository.findLowStockProducts().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ProductDto addStock(Long id, int quantity) {
        Product product = findProductOrThrow(id);
        product.setStockQuantity(product.getStockQuantity() + quantity);
        return toDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto reduceStock(Long id, int quantity) {
        Product product = findProductOrThrow(id);
        if (product.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock for product '" + product.getName() +
                    "'. Available: " + product.getStockQuantity() + ", requested: " + quantity);
        }
        product.setStockQuantity(product.getStockQuantity() - quantity);
        return toDto(productRepository.save(product));
    }

    Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Supplier resolveSupplier(Long supplierId) {
        if (supplierId == null) {
            return null;
        }
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));
    }

    ProductDto toDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .category(product.getCategory())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .lowStockThreshold(product.getLowStockThreshold())
                .supplierId(product.getSupplier() != null ? product.getSupplier().getId() : null)
                .supplierName(product.getSupplier() != null ? product.getSupplier().getName() : null)
                .build();
    }
}
