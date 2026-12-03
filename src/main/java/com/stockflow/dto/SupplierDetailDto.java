package com.stockflow.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierDetailDto {

    private Long id;
    private String name;
    private String contactPhone;
    private String email;
    private String address;
    private List<ProductDto> products;
}
