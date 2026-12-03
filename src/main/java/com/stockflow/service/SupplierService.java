package com.stockflow.service;

import com.stockflow.dto.ProductDto;
import com.stockflow.dto.SupplierDetailDto;
import com.stockflow.dto.SupplierDto;
import com.stockflow.exception.ConflictException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.Supplier;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    @Transactional
    public SupplierDto create(SupplierDto dto) {
        Supplier supplier = Supplier.builder()
                .name(dto.getName())
                .contactPhone(dto.getContactPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .build();
        return toDto(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierDto update(Long id, SupplierDto dto) {
        Supplier supplier = findSupplierOrThrow(id);
        supplier.setName(dto.getName());
        supplier.setContactPhone(dto.getContactPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        return toDto(supplierRepository.save(supplier));
    }

    @Transactional
    public void delete(Long id) {
        Supplier supplier = findSupplierOrThrow(id);
        
        // Check if supplier has linked products
        long linkedProductsCount = productRepository.findBySupplierId(id).size();
        if (linkedProductsCount > 0) {
            throw new ConflictException(
                "Cannot delete supplier with linked products. " +
                "Please reassign or delete " + linkedProductsCount + " product(s) first."
            );
        }
        
        supplierRepository.delete(supplier);
    }

    @Transactional(readOnly = true)
    public List<SupplierDto> listAll() {
        return supplierRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupplierDetailDto getByIdWithProducts(Long id) {
        Supplier supplier = findSupplierOrThrow(id);
        List<ProductDto> products = productRepository.findBySupplierId(id).stream()
                .map(productService::toDto)
                .toList();

        return SupplierDetailDto.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contactPhone(supplier.getContactPhone())
                .email(supplier.getEmail())
                .address(supplier.getAddress())
                .products(products)
                .build();
    }

    Supplier findSupplierOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
    }

    private SupplierDto toDto(Supplier supplier) {
        return SupplierDto.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contactPhone(supplier.getContactPhone())
                .email(supplier.getEmail())
                .address(supplier.getAddress())
                .build();
    }
}
