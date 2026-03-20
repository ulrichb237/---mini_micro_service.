package com.stockmanager.stockservice.mapper;

import com.stockmanager.stockservice.entity.Supplier;
import com.stockmanager.stockservice.dto.supplier.SupplierDTO;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")

public interface SupplierMapper {
    SupplierDTO mapSupplierToSupplierDTO(Supplier supplier);
    List<SupplierDTO>mapSuppliersToSupplierDTOs (List<Supplier> suppliers);

    @Mapping(target = "id", ignore = true)
    Supplier mapSupplierDTOToSupplier(SupplierDTO supplierDTO);
}
