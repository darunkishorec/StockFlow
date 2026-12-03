package com.stockflow.repository;

import com.stockflow.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s")
    BigDecimal sumTotalRevenue();

    // Eagerly fetch items + product in one query to avoid N+1
    @Query("SELECT DISTINCT s FROM Sale s LEFT JOIN FETCH s.items i LEFT JOIN FETCH i.product ORDER BY s.saleDate DESC")
    List<Sale> findAllWithItems();

    @Query("SELECT DISTINCT s FROM Sale s LEFT JOIN FETCH s.items i LEFT JOIN FETCH i.product WHERE s.id = :id")
    Optional<Sale> findByIdWithItems(@org.springframework.data.repository.query.Param("id") Long id);

    // Monthly revenue for sales trend (last N months)
    @Query("SELECT FUNCTION('YEAR', s.saleDate), FUNCTION('MONTH', s.saleDate), SUM(s.totalAmount) " +
           "FROM Sale s WHERE s.saleDate >= :from GROUP BY FUNCTION('YEAR', s.saleDate), FUNCTION('MONTH', s.saleDate) " +
           "ORDER BY FUNCTION('YEAR', s.saleDate), FUNCTION('MONTH', s.saleDate)")
    List<Object[]> monthlySalesSince(@org.springframework.data.repository.query.Param("from") LocalDateTime from);
}
