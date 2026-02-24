package com.project.product.service;

import com.project.product.dto.*;
import com.project.product.entity.Category;
import com.project.product.entity.Product;
import com.project.product.exception.BadRequestException;
import com.project.product.exception.ResourceNotFoundException;
import com.project.product.repository.CategoryRepository;
import com.project.product.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {
        return productRepository.findProducts()
                .stream()
                .map(product -> mapToResponse(product))
                .toList();
    }

    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException("Product name already exists");
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(category);
        product.setStock(request.getStock());

        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAvailableProducts() {

        return productRepository.findAvailableProducts()
                .stream()
                .map(product -> mapToResponse(product))
                .toList();
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if(request.getName() != null || request.getName().equalsIgnoreCase("")){
            if (productRepository.existsByNameIgnoreCase(
                    request.getName())) {
                throw new BadRequestException("Product name already exists");
            }
            product.setName(request.getName());
        }
        if(request.getCategoryId() != null){
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Category not found"));
            product.setCategory(category);
        }

        if (request.getDescription() != null)
            product.setDescription(request.getDescription());
        if (request.getPrice() != null)
            product.setPrice(request.getPrice());
        if (request.getStock() != null)
            product.setStock(request.getStock());

        return mapToResponse(product);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found");
        }

        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(product -> mapToResponse(product))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findByIdWithCategory(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));
        return mapToResponse(product);
    }

    private ProductResponse mapToResponse(Product data){
        return new ProductResponse(data.getId(),
                data.getName(),
                data.getDescription(),
                data.getPrice(),
                data.getStock(),
                data.getCategory().getName(),
                data.getCreatedAt(),
                data.getUpdatedAt());
    }

}
