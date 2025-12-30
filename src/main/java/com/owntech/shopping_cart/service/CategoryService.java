package com.owntech.shopping_cart.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.owntech.shopping_cart.model.Category;


public interface CategoryService{
    public Category saveCategory(Category category);
    Category updateCategory(Category category); // <-- ADD THIS
    public boolean existCategory(String name);
    public List<Category> getAllCategories();
    public Boolean deleteCategory(Long id);
    public Category getCategoryById(Long id);
    public List<Category> getAllActiveCategory();
    public Page<Category> getAllCategoriPagination(Integer pageNo,Integer pageSize);
}