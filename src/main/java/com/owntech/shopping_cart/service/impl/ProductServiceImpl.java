package com.owntech.shopping_cart.service.impl;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.ProductOrder;
import com.owntech.shopping_cart.repository.ProductRepository;
import com.owntech.shopping_cart.repository.ProductOrderRepository;
import com.owntech.shopping_cart.service.ProductService;


@Service
public class ProductServiceImpl implements ProductService{

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductOrderRepository productOrderRepository;

    @Override
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
      return productRepository.findAll();
    }

      @Override
    public Page<Product> getAllProductsPagination(Integer pageNo, Integer pageSize) {
    Pageable pageable= PageRequest.of(pageNo,pageSize);
    return productRepository.findAll(pageable);
    }


    @Override
    public Boolean deleteProduct(Long id) {
     Product product=productRepository.findById(id).orElse(null);
     if(!ObjectUtils.isEmpty(product)){
        productRepository.delete(product);
        return true;
     }
     return false;
    }

    @Override
    public Product getProductById(Long id) {
       Product product= productRepository.findById(id).orElse(null);
       return product;
    }

    @Override
    public List<Product> getAllActiveProducts(String category) {
      List<Product>products=null;
      if(ObjectUtils.isEmpty(category)){
       products= productRepository.findByisActiveTrue();
      }
      else{
        products= productRepository.findByCategory(category);
      }
      return products;
    }

    @Override
    public List<Product> searchProduct(String ch) {
     return  productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch);
    
    }
    @Override
    public Page<Product> searchProductPagination(Integer pageNo, Integer pageSize, String ch) {
    Pageable pageable= PageRequest.of(pageNo,pageSize);
     return productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, pageable);
    }

    @Override
    public Page<Product> getAllActiveProductPagination(Integer pageNo, Integer pageSize,String category) {

      Pageable pageable= PageRequest.of(pageNo,pageSize);
      Page<Product> pageProduct=null;

      
      if(ObjectUtils.isEmpty(category)){
       pageProduct= productRepository.findByIsActiveTrue(pageable);
      }
      else{
        pageProduct= productRepository.findByCategory(pageable,category);
      }

      return pageProduct;
    }

    @Override
    public Page<Product> serachActiveProductPagination(Integer pageNo, Integer pageSize,String category,String ch) {
      Page<Product> pageProduct=null;

      Pageable pageable= PageRequest.of(pageNo,pageSize);
      pageProduct= productRepository.findByisActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, pageable);
      
      // if(ObjectUtils.isEmpty(category)){
      //  pageProduct= productRepository.findByIsActiveTrue(pageable);
      // }
      // else{
      //   pageProduct= productRepository.findByCategory(pageable,category);
      // }

      return pageProduct;
    }

  @Override
  public Page<Product> getProductsByPriceRangePagination(Integer pageNo, Integer pageSize, String category,
      Double minPrice, Double maxPrice) {
    Pageable pageable = PageRequest.of(pageNo, pageSize);

    // If min/max not provided, fall back to normal pagination
    if (minPrice == null || maxPrice == null) {
      return getAllActiveProductPagination(pageNo, pageSize, category);
    }

    Page<Product> pageProduct = null;
    if (ObjectUtils.isEmpty(category)) {
      pageProduct = productRepository.findByIsActiveTrueAndDiscountPriceBetween(minPrice, maxPrice, pageable);
    } else {
      pageProduct = productRepository.findByCategoryAndIsActiveTrueAndDiscountPriceBetween(category, minPrice,
          maxPrice, pageable);
    }

    return pageProduct;
  }

  @Override
  public List<Product> getTrendingProducts() {
    // Get trending products (most ordered) using the repository query
    // This already returns List<Product> sorted by order count DESC
    List<Product> trendingProducts = productOrderRepository.findTrendingProducts();
    
    // Limit to top 10 and return
    return trendingProducts.stream()
        .limit(12)
        .toList();
  }

  @Override
  public List<Product> getTrendingProductsWithOffset(Integer limit, Integer offset) {
    // Get trending products with specified limit and offset
    return productOrderRepository.findTrendingProductsWithLimit(limit, offset);
  }
  
    
   
    
}
