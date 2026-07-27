package com.jansamadhan.service;

import com.jansamadhan.dto.request.CategoryRequestDTO;
import com.jansamadhan.dto.response.CategoryResponseDTO;

import java.util.List;

public interface CategoryService {
    CategoryResponseDTO createCategory(CategoryRequestDTO dto);
    CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO dto);
    CategoryResponseDTO getCategoryById(Long id);
    List<CategoryResponseDTO> getAllCategories();
    List<CategoryResponseDTO> getCategoriesByDepartment(Long departmentId);
    void deleteCategory(Long id);
}
