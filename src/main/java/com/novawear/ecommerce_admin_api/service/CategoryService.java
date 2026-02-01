package com.novawear.ecommerce_admin_api.service;

import com.novawear.ecommerce_admin_api.dto.category.CategoryRequest;
import com.novawear.ecommerce_admin_api.dto.category.CategoryResponse;
import com.novawear.ecommerce_admin_api.entity.Category;
import com.novawear.ecommerce_admin_api.exception.ResourceNotFoundException;
import com.novawear.ecommerce_admin_api.repository.CategoryRepository;
import com.novawear.ecommerce_admin_api.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable).map(this::toResponse);
    }

    public CategoryResponse getById(Long id) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        return toResponse(cat);
    }

    public CategoryResponse create(CategoryRequest request) {
        String slug = request.getSlug() != null && !request.getSlug().isBlank()
                ? SlugUtil.slugify(request.getSlug())
                : SlugUtil.slugify(request.getName());

        if (categoryRepository.existsBySlug(slug)) {
            throw new RuntimeException("Category slug already exists: " + slug);
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setSlug(slug);
        category.setDescription(request.getDescription());
        category = categoryRepository.save(category);
        return toResponse(category);
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        String slug = request.getSlug() != null && !request.getSlug().isBlank()
                ? SlugUtil.slugify(request.getSlug())
                : SlugUtil.slugify(request.getName());

        if (categoryRepository.existsBySlugAndIdNot(slug, id)) {
            throw new RuntimeException("Category slug already exists: " + slug);
        }

        category.setName(request.getName());
        category.setSlug(slug);
        category.setDescription(request.getDescription());
        category = categoryRepository.save(category);
        return toResponse(category);
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", id);
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .slug(c.getSlug())
                .description(c.getDescription())
                .build();
    }
}
