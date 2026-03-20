package com.stockmanager.stockservice.service;
import com.stockmanager.stockservice.dto.product.ProductDTO;
import com.stockmanager.stockservice.entity.Product;
import com.stockmanager.stockservice.exception.BusinessException;
import com.stockmanager.stockservice.mapper.ProductMapper;
import com.stockmanager.stockservice.repository.ProductRepository;
import com.stockmanager.stockservice.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.stockmanager.stockservice.entity.Supplier;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductMapper productMapper;
//    private ProductMapper  productMapper= Mappers.getMapper(ProductMapper.class);

    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    public Page<ProductDTO> getAllProductsPaginated(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(productMapper::mapproductToProductDTO);
    }
    //MAPPAGE MANUEL ENTITY DTO
    /*
    public ProductDTO toDTO(Product product){
        ProductDTO productDTO= new ProductDTO();
        return  new ProductDTO( product.getId(),product.getName(),product.getDescription());





    }*/
    //MAPPAGE AUTOMATIQUE ENTITY DTO WITH MAPSTRUCT
   /* public ProductDTO toDTO(Product product){
        ProductDTO productDTO= productMapper.mapproductToProductDTO(product);
        return productDTO;
    }*/



   public Product saveProduct(Product product){
        if (product.getQuantity() < product.getMinStockThreshold()) throw new IllegalArgumentException("Stock trop bas");

        return productRepository.save(product);
    }


    public Product getProductById(Long id){
         return productRepository.findById(id).orElseThrow(()-> new BusinessException("Produit non trouvé avec id: " + id));
     }

    public List<Product> getLowStockProducts(Integer threshold){
        return productRepository.findByQuantityLessThan(threshold);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new BusinessException("Produit non trouvé pour suppression avec id: " + id);
        }
        productRepository.deleteById(id);
    }

    public ProductDTO createProductFromDTO(ProductDTO productDTO) {
        Supplier supplier = supplierRepository.findById(productDTO.getSupplierId())
                .orElseThrow(() -> new BusinessException("Fournisseur non trouvé avec id: " + productDTO.getSupplierId()));

        Product product = productMapper.mapProductDTOToProduct(productDTO);
        product.setSupplier(supplier);

        Product savedProduct = saveProduct(product);

        return productMapper.mapproductToProductDTO(savedProduct);
    }

    public ProductDTO updateProductFromDTO(Long id, ProductDTO productDTO) {
        Product existingProduct = getProductById(id);

        Supplier supplier = supplierRepository.findById(productDTO.getSupplierId())
                .orElseThrow(() -> new BusinessException("Fournisseur non trouvé avec id: " + productDTO.getSupplierId()));

        existingProduct.setName(productDTO.getName());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setQuantity(productDTO.getQuantity());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setMinStockThreshold(productDTO.getMinStockThreshold());
        existingProduct.setSupplier(supplier);

        Product savedProduct = saveProduct(existingProduct);

        return productMapper.mapproductToProductDTO(savedProduct);
    }

    public ProductDTO addStock(Long id, Integer amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("La quantité à ajouter doit être positive");
        }
        Product product = getProductById(id);
        product.setQuantity(product.getQuantity() + amount);
        Product saved = productRepository.save(product);
        return productMapper.mapproductToProductDTO(saved);
    }

    public ProductDTO removeStock(Long id, Integer amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("La quantité à retirer doit être positive");
        }
        Product product = getProductById(id);
        if (product.getQuantity() < amount) {
            throw new IllegalArgumentException("Stock insuffisant pour retirer " + amount + " unités");
        }
        product.setQuantity(product.getQuantity() - amount);
        Product saved = saveProduct(product); // pour validation stock bas
        return productMapper.mapproductToProductDTO(saved);
    }

    public Double getTotalInventoryValue() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .mapToDouble(product -> product.getPrice() * product.getQuantity())
                .sum();
    }

    public List<ProductDTO> searchProductsByName(String name) {
        List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
        return productMapper.mapProductsToProductDTOs(products);
    }

    public Page<ProductDTO> searchProductsByNamePaginated(String name, Pageable pageable) {
        Page<Product> products = productRepository.findByNameContainingIgnoreCase(name, pageable);
        return products.map(productMapper::mapproductToProductDTO);
    }

    public List<ProductDTO> getProductsBySupplier(Long supplierId) {
        List<Product> products = productRepository.findBySupplierId(supplierId);
        return productMapper.mapProductsToProductDTOs(products);
    }
}

