package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByTenContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Product> findByGiaBetween(Double min, Double max, Pageable pageable);

    Page<Product> findByGiaGreaterThanEqual(Double min, Pageable pageable);

    Page<Product> findByGiaLessThanEqual(Double max, Pageable pageable);

    Page<Product> findByTenContainingIgnoreCaseAndGiaBetween(String keyword, Double min, Double max, Pageable pageable);

    Page<Product> findByTenContainingIgnoreCaseAndGiaGreaterThanEqual(String ten, Double min, Pageable pageable);
    Page<Product> findByTenContainingIgnoreCaseAndGiaLessThanEqual(String ten, Double max, Pageable pageable);
}
