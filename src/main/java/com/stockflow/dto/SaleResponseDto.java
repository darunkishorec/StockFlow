package com.stockflow.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleResponseDto {

    private Long id;
    private LocalDateTime saleDate;
    private BigDecimal totalAmount;
    private List<SaleItemResponseDto> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SaleItemResponseDto {
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal priceAtSale;
    }
}
