package com.stockmanager.stockservice.mapper;
import com.stockmanager.stockservice.dto.product.ProductDTO;
import com.stockmanager.stockservice.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "supplierId", expression = "java(product.getSupplier() != null ? product.getSupplier().getId() : null)")
    ProductDTO mapproductToProductDTO(Product product);
    List<ProductDTO> mapProductsToProductDTOs(List<Product> products);

    @Mapping(target = "supplier", ignore = true)
    @Mapping(target = "id", ignore = true)
    Product mapProductDTOToProduct(ProductDTO productDTO);

}
