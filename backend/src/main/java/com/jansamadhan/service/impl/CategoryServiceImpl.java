package com.jansamadhan.service.impl;

import com.jansamadhan.dto.mapper.CategoryMapper;
import com.jansamadhan.dto.request.CategoryRequestDTO;
import com.jansamadhan.dto.response.CategoryResponseDTO;
import com.jansamadhan.entity.Category;
import com.jansamadhan.repository.CategoryRepository;
import com.jansamadhan.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO dto) {
        Category category = categoryMapper.toCategory(dto);
        return categoryMapper.toCategoryResponseDTO(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO dto) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(dto.getName());
        return categoryMapper.toCategoryResponseDTO(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .map(categoryMapper::toCategoryResponseDTO)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toCategoryResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getCategoriesByDepartment(Long departmentId) {
        // implementation for filtering by dept
        return categoryRepository.findAll().stream()
                .filter(c -> c.getDepartment() != null && c.getDepartment().getId().equals(departmentId))
                .map(categoryMapper::toCategoryResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
        category.setDeleted(true);
        categoryRepository.save(category);
    }
}
