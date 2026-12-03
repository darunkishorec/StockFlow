package com.stockflow.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponseDto {

    private long totalProducts;
    private long totalStockUnits;
    private long lowStockCount;
    private long totalSalesCount;
    private BigDecimal totalRevenue;

    // Monthly sales trend — last 6 months, oldest first
    private List<MonthlySalesDto> salesTrend;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MonthlySalesDto {
        private int year;
        private int month;
        private String label;        // e.g. "Jun", "Jul"
        private BigDecimal revenue;
        private long salesCount;
    }
}
