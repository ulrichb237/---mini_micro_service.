package com.stockmanager.stockservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name ="produits")
public class Product {
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getMinStockThreshold() {
        return minStockThreshold;
    }

    public void setMinStockThreshold(Integer minStockThreshold) {
        this.minStockThreshold = minStockThreshold;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "id_produit")
    private long  id;

    @NotBlank(message = "nom obligatoire")
    @Size(min=2 ,max=100)
    @Column(nullable = false)
    private String name;
    @Column
    @Size(max=500)
    private String description;

    @Column(nullable = false)
    @Min(value = 0, message = "quantite non negative")
    private Integer quantity;
    @Column(nullable = false)
    @DecimalMin(value = "0.0",message ="prix non negatif" )
    private Double price;

    @Column(name ="SEUIL_MIN_STOCK", nullable =  false)
    @Min(value = 1,message ="seuil minimun au moin 1" )
    private Integer minStockThreshold;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false , foreignKey = @ForeignKey(name = "FK_supplier_product"))
    private Supplier supplier;
}
