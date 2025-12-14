package com.owntech.shopping_cart.service;

import java.util.List;
import java.util.Locale.Category;

import org.springframework.data.domain.Page;

import com.owntech.shopping_cart.model.Product;

public interface ProductService {
    public Product saveProduct(Product product);
    public List<Product> getAllProducts();
    public Boolean deleteProduct(Long id);
    public Product getProductById(Long id);
    public List<Product> getAllActiveProducts(String category);
    public List<Product> searchProduct(String ch);
    public Page<Product> getAllActiveProductPagination(Integer pageNo,Integer pageSize,String category);
    public Page<Product> searchProductPagination(Integer pageNo,Integer pageSize,String ch);
    public Page<Product> getAllProductsPagination(Integer pageNo,Integer pageSize);
    public Page<Product> serachActiveProductPagination(Integer pageNo, Integer pageSize,String category,String ch);
    
    // Pagination with optional price range filtering (minPrice and maxPrice can be null)
    public Page<Product> getProductsByPriceRangePagination(Integer pageNo, Integer pageSize, String category,
        Double minPrice, Double maxPrice);

    // Get trending products (most ordered)
    public List<Product> getTrendingProducts();

    // Get trending products with limit and offset for "Load More" functionality
    public List<Product> getTrendingProductsWithOffset(Integer limit, Integer offset);

}
