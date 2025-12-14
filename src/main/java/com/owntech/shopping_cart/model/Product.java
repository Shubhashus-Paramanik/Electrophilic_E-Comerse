package com.owntech.shopping_cart.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;
    private String category;
    @Column(columnDefinition = "TEXT")
    private String specification;
    @Column(columnDefinition = "TEXT")
    private String warranty;  
    private String timeOfWarranty;
    private double price;
    private long stock;
    private String imageName;
    private String image2;
    private String image3;
    private String image4;
    private Double discount;
    private Double discountPrice;
    private Boolean isActive;
    
    
}
