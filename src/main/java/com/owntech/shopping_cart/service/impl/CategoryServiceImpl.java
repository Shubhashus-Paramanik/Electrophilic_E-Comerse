package com.owntech.shopping_cart.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.owntech.shopping_cart.model.Category;
import com.owntech.shopping_cart.repository.CategoryRepository;
import com.owntech.shopping_cart.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService{
@Autowired
private CategoryRepository categoryRepository;
    @Override
    public Category saveCategory(Category category) {
       return categoryRepository.save(category);
    }

  
    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public boolean existCategory(String name) {
      return categoryRepository.existsByName(name);
    }


    @Override
    public Boolean deleteCategory(Long id) {
      Category category=categoryRepository.findById(id).orElse(null);
      if(!ObjectUtils.isEmpty(category)){
        categoryRepository.delete(category);
        return true;
      }
      return false;
    }


    @Override
    public Category getCategoryById(Long id) {
      Category category=categoryRepository.findById(id).orElse(null);
      return category;
    }


    @Override
    public List<Category> getAllActiveCategory() {
    List<Category> categoryList= categoryRepository.findByIsActiveTrue();
     return categoryList;
    }


    @Override
    public Page<Category> getAllCategoryPagination(Integer pageNo,Integer pageSize) {
     Pageable pageable= PageRequest.of(pageNo, pageSize);
     return categoryRepository.findAll(pageable);

      
    }


    @Override
    public Category updateCategory(Category category) {
      return categoryRepository.save(category); // just like banner update
    }

    
}
