package com.example.store.repository;

import com.example.store.entity.Customer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Query("""
        SELECT c FROM Customer c
        WHERE LOWER(c.name) LIKE CONCAT('%', LOWER(:q), '%')
          AND LOWER(:q) NOT LIKE '% %'
        """)
    List<Customer> searchByNameWordSubstring(@Param("q") String q);
}
