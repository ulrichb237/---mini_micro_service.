package com.stockmanager.stockservice.repository;


import com.stockmanager.stockservice.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier,Long> {


    public Supplier findByEmail(String email);

    List<Supplier> findByNameContainingIgnoreCase(String name);
    Page<Supplier> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Override
    Optional<Supplier> findById(Long aLong);
}
