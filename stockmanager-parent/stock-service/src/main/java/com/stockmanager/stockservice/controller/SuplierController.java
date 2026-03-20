package com.stockmanager.stockservice.controller;

import com.stockmanager.stockservice.dto.supplier.SupplierDTO;
import com.stockmanager.stockservice.entity.Supplier;
import com.stockmanager.stockservice.mapper.SupplierMapper;
import com.stockmanager.stockservice.service.SupplierService;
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
@RequestMapping("/api/supplier")
@Tag(name = "Fournisseurs", description = "Gestion des fournisseurs : CRUD, recherche, pagination")
@SecurityRequirement(name = "bearerAuth")
public class SuplierController {
    @Autowired
    //injection of class service and mapper
    private final SupplierService supplierService;
    private  final SupplierMapper supplierMapper;
    // initialisation
    SuplierController(SupplierService supplierService, SupplierMapper supplierMapper){
        this.supplierService=supplierService;
        this.supplierMapper=supplierMapper;
    }
    @Operation(summary = "Lister tous les fournisseurs", description = "Retourne la liste complète des fournisseurs ou une page paginée si paramètres fournis")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste ou page de fournisseurs récupérée"),
        @ApiResponse(responseCode = "401", description = "Non autorisé", content = @Content)
    })
    //rest mapping to displays all supplier
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllSupplier(
            @Parameter(description = "Numéro de page (0-based)", example = "0") @RequestParam(required = false) Integer page,
            @Parameter(description = "Taille de la page", example = "10") @RequestParam(required = false, defaultValue = "10") Integer size){
        if (page != null) {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupplierDTO> supplierPage = supplierService.getAllSuppliersPaginated(pageable);
            return ResponseEntity.ok(supplierPage);
        } else {
            List<Supplier> suppliers=supplierService.getAllSuppliers();
            List<SupplierDTO> supplierDTOS=supplierMapper.mapSuppliersToSupplierDTOs(suppliers);
            return ResponseEntity.ok(supplierDTOS);
        }
    }
    //rest mapping to create new supplier
    @PreAuthorize("hasAuthority('WRITE')")
    @PostMapping
    public ResponseEntity<SupplierDTO> saveSuplier(@RequestBody  Supplier supplier){
        Supplier savedsuplier= supplierService.saveSupplier(supplier);
        SupplierDTO supplierDTO=supplierMapper.mapSupplierToSupplierDTO(savedsuplier);
        return ResponseEntity.ok(supplierDTO);
    }
    //rest to search supplier by his id
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<SupplierDTO> searchById(@PathVariable Long id){
        Supplier supplierid=supplierService.getSupplierById(id);
        SupplierDTO supplierDTO=supplierMapper.mapSupplierToSupplierDTO(supplierid);
        return ResponseEntity.ok(supplierDTO);

    }
    //rest mapping to seach suplier by his email
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/{email}")
    public  ResponseEntity<SupplierDTO> getsuplierbyemail(@PathVariable String email){
        Supplier supplieremail=supplierService.getSupplierByEmail(email);
        SupplierDTO supplierDTO=supplierMapper.mapSupplierToSupplierDTO( supplieremail);

 return ResponseEntity.ok(supplierDTO);

    }
@PreAuthorize("hasAuthority('WRITE')")
    @PutMapping("/{id}")
    public ResponseEntity<SupplierDTO> updateSupplier(@PathVariable Long id, @RequestBody SupplierDTO supplierDTO) {
        SupplierDTO updatedSupplierDTO = supplierService.updateSupplierFromDTO(id, supplierDTO);
        return ResponseEntity.ok(updatedSupplierDTO);
    }
@PreAuthorize("hasAuthority('WRITE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/search/paginated")
    public ResponseEntity<Page<SupplierDTO>> searchSuppliersByNamePaginated(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SupplierDTO> suppliers = supplierService.searchSuppliersByNamePaginated(name, pageable);
        return ResponseEntity.ok(suppliers);
    }

}
