package com.example.store.repository;

import com.example.store.entity.Product;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT o.id FROM Order o JOIN o.products p WHERE p.id = :productId")
    List<Long> findOrderIdsByProductId(@Param("productId") Long productId);

    @EntityGraph(attributePaths = "orders")
    List<Product> findAll();

    @EntityGraph(attributePaths = "orders")
    Optional<Product> findById(Long id);
}
