package com.stockflow.service;

import com.stockflow.dto.DashboardResponseDto;
import com.stockflow.dto.DashboardResponseDto.MonthlySalesDto;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;

    private static final int TREND_MONTHS = 6;

    @Transactional(readOnly = true)
    public DashboardResponseDto getDashboard() {
        return DashboardResponseDto.builder()
                .totalProducts(productRepository.count())
                .totalStockUnits(productRepository.sumTotalStock())
                .lowStockCount(productRepository.countLowStockProducts())
                .totalSalesCount(saleRepository.count())
                .totalRevenue(saleRepository.sumTotalRevenue())
                .salesTrend(buildSalesTrend())
                .build();
    }

    private List<MonthlySalesDto> buildSalesTrend() {
        LocalDateTime from = LocalDateTime.now()
                .withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0).withNano(0)
                .minusMonths(TREND_MONTHS - 1);

        List<Object[]> rows = saleRepository.monthlySalesSince(from);

        // Build a map keyed by year*100+month for quick lookup
        Map<Integer, BigDecimal> revenueMap = new LinkedHashMap<>();
        for (Object[] row : rows) {
            int year  = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal revenue = (BigDecimal) row[2];
            revenueMap.put(year * 100 + month, revenue);
        }

        // Build ordered list covering all TREND_MONTHS slots (fill gaps with zero)
        List<MonthlySalesDto> trend = new ArrayList<>();
        LocalDateTime cursor = from;
        for (int i = 0; i < TREND_MONTHS; i++) {
            int year  = cursor.getYear();
            int month = cursor.getMonthValue();
            int key   = year * 100 + month;
            String label = Month.of(month).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            trend.add(MonthlySalesDto.builder()
                    .year(year)
                    .month(month)
                    .label(label)
                    .revenue(revenueMap.getOrDefault(key, BigDecimal.ZERO))
                    .build());

            cursor = cursor.plusMonths(1);
        }
        return trend;
    }
}
