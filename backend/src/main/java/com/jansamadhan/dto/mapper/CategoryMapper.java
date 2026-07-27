package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.request.CategoryRequestDTO;
import com.jansamadhan.dto.response.CategoryResponseDTO;
import com.jansamadhan.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public CategoryResponseDTO toCategoryResponseDTO(Category category) {
        if (category == null) {
            return null;
        }
        return CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .departmentId(category.getDepartment() != null ? category.getDepartment().getId() : null)
                .departmentName(category.getDepartment() != null ? category.getDepartment().getName() : null)
                .build();
    }
    
    public Category toCategory(CategoryRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return category;
    }
}
