package com.example.demo.repository;

import com.example.demo.model.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Page<Invoice> findByTenNguoiDungContainingIgnoreCase(String keyword, Pageable pageable);

    @Query("SELECT i FROM Invoice i " +
            "WHERE i.ngayTao >= :startDate AND i.ngayTao <= :endDate " +
            "ORDER BY i.ngayTao DESC")
    Page<Invoice> findByNgayTaoBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

}
