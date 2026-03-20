package com.stockmanager.stockservice.repository;

import com.stockmanager.stockservice.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository <Product,Long>{
    List<Product> findByQuantityLessThan(Integer quantity);
    List<Product> findByNameContainingIgnoreCase(String name);
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<Product> findBySupplierId(Long supplierId);
    long countBySupplierId(Long supplierId);

}
