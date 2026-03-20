package com.stockmanager.stockservice.controller;

import com.stockmanager.stockservice.dto.product.ProductDTO;
import com.stockmanager.stockservice.entity.Product;
import com.stockmanager.stockservice.mapper.ProductMapper;
import com.stockmanager.stockservice.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Produits", description = "Gestion des produits : CRUD, recherche, pagination")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {


    @Autowired
    private final ProductMapper productMapper;
    private final ProductService productService;

    public ProductController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

@Operation(summary = "Lister tous les produits", description = "Retourne la liste complète des produits ou une page paginée si paramètres fournis")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste ou page de produits récupérée"),
        @ApiResponse(responseCode = "401", description = "Non autorisé", content = @Content)
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @Parameter(description = "Numéro de page (0-based)", example = "0") @RequestParam(required = false) Integer page,
            @Parameter(description = "Taille de la page", example = "10") @RequestParam(required = false, defaultValue = "10") Integer size) {
        if (page != null) {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductDTO> productPage = productService.getAllProductsPaginated(pageable);
            return ResponseEntity.ok(productPage);
        } else {
            List<Product> products = productService.getAllProducts();
            List<ProductDTO> productDTOs = productMapper.mapProductsToProductDTOs(products);
            return ResponseEntity.ok(productDTOs);
        }
    }
    @PreAuthorize("hasAuthority('WRITE')")
     @PostMapping
      public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO productDTO) {

         ProductDTO savedProductDTO = productService.createProductFromDTO(productDTO);
          return ResponseEntity.ok(savedProductDTO); }
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        ProductDTO productDTO = productMapper.mapproductToProductDTO(product);
        return ResponseEntity.ok(productDTO);


    }
@PreAuthorize("hasAuthority('READ')")
    @GetMapping("/low-stock/{threshold}")
    public ResponseEntity<List<ProductDTO>> getLowStockProducts(@PathVariable Integer threshold) {
        List<Product> lowStockProducts = productService.getLowStockProducts(threshold);
        List<ProductDTO> productDTOs = productMapper.mapProductsToProductDTOs(lowStockProducts);
        return ResponseEntity.ok(productDTOs);
    }
@PreAuthorize("hasAuthority('WRITE')")

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        ProductDTO updatedProductDTO = productService.updateProductFromDTO(id, productDTO);
        return ResponseEntity.ok(updatedProductDTO);
    }
@PreAuthorize("hasAuthority('WRITE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
@PreAuthorize("hasAuthority('WRITE')")
    @PutMapping("/{id}/add-stock")
    public ResponseEntity<ProductDTO> addStock(@PathVariable Long id, @RequestParam Integer amount) {
        ProductDTO productDTO = productService.addStock(id, amount);
        return ResponseEntity.ok(productDTO);
    }
@PreAuthorize("hasAuthority('WRITE')")
    @PutMapping("/{id}/remove-stock")
    public ResponseEntity<ProductDTO> removeStock(@PathVariable Long id, @RequestParam Integer amount) {
        ProductDTO productDTO = productService.removeStock(id, amount);
        return ResponseEntity.ok(productDTO);
    }
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/inventory-value")
    public ResponseEntity<Double> getTotalInventoryValue() {
        Double totalValue = productService.getTotalInventoryValue();
        return ResponseEntity.ok(totalValue);
    }
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProductsByName(@RequestParam String name) {
        List<ProductDTO> products = productService.searchProductsByName(name);
        return ResponseEntity.ok(products);
    }
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
@GetMapping("/supplier/{supplierId}")
public ResponseEntity<List<ProductDTO>> getProductsBySupplier(@PathVariable Long supplierId) {
    List<ProductDTO> products = productService.getProductsBySupplier(supplierId);
    return ResponseEntity.ok(products);
}

@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
@GetMapping("/search/paginated")
public ResponseEntity<Page<ProductDTO>> searchProductsByNamePaginated(
        @RequestParam String name,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
    Pageable pageable = PageRequest.of(page, size);
    Page<ProductDTO> products = productService.searchProductsByNamePaginated(name, pageable);
    return ResponseEntity.ok(products);
}
}
