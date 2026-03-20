package com.stockmanager.stockservice.service;

import com.stockmanager.stockservice.exception.BusinessException;
import com.stockmanager.stockservice.dto.supplier.SupplierDTO;
import com.stockmanager.stockservice.entity.Supplier;
import com.stockmanager.stockservice.mapper.SupplierMapper;
import com.stockmanager.stockservice.repository.ProductRepository;
import com.stockmanager.stockservice.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {
    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierMapper supplierMapper;


    public List<Supplier> getAllSuppliers(){

        return supplierRepository.findAll();
    }

    public Page<SupplierDTO> getAllSuppliersPaginated(Pageable pageable) {
        Page<Supplier> suppliers = supplierRepository.findAll(pageable);
        return suppliers.map(supplierMapper::mapSupplierToSupplierDTO);
    }

    public Supplier saveSupplier(Supplier supplier){
        if (supplier.getEmail() == null || !supplier.getEmail().contains("@"))
            throw new IllegalArgumentException("Email invalide");
        return supplierRepository.save(supplier);

    }

     public Supplier getSupplierById(Long id){
        return supplierRepository.findById(id).orElseThrow(()->new IllegalArgumentException("forniseur n'existepas"));
    }

   public  Supplier getSupplierByEmail(String email){

        return supplierRepository.findByEmail(email);
    }


   public SupplierDTO updateSupplierFromDTO(Long id, SupplierDTO supplierDTO) {
       Supplier existingSupplier = getSupplierById(id);

       existingSupplier.setName(supplierDTO.getName());
       existingSupplier.setContact(supplierDTO.getContact());
       existingSupplier.setEmail(supplierDTO.getEmail());

       Supplier savedSupplier = saveSupplier(existingSupplier);

       return supplierMapper.mapSupplierToSupplierDTO(savedSupplier);
   }

   public void deleteSupplier(Long id) {
       // Vérifier si le fournisseur a des produits associés
       long productCount = productRepository.countBySupplierId(id);
       if (productCount > 0) {
           throw new BusinessException("Impossible de supprimer le fournisseur car il a " + productCount + " produit(s) associé(s)");
       }
       supplierRepository.deleteById(id);
   }

   public List<SupplierDTO> searchSuppliersByName(String name) {
       List<Supplier> suppliers = supplierRepository.findByNameContainingIgnoreCase(name);
       return supplierMapper.mapSuppliersToSupplierDTOs(suppliers);
   }

   public Page<SupplierDTO> searchSuppliersByNamePaginated(String name, Pageable pageable) {
       Page<Supplier> suppliers = supplierRepository.findByNameContainingIgnoreCase(name, pageable);
       return suppliers.map(supplierMapper::mapSupplierToSupplierDTO);
   }

}
