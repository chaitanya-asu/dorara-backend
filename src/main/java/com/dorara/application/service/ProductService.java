package com.dorara.application.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dorara.application.dto.ProductResponse;
import com.dorara.application.entity.Product;
import com.dorara.application.repository.ProductRepository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.dorara.application.exception.ResourceNotFoundException;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;
    
    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .title(product.getTitle())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .imageUrl("http://localhost:8080/" + product.getImageUrl())
                .rating(product.getRating())
                .build();
    }

    // ✅ Get all products
    public Page<ProductResponse> getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction,
            String category,
            String keyword
    ) {

        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;

        if (category != null && keyword != null) {
            productPage = productRepository
                    .findByCategoryIgnoreCaseAndTitleContainingIgnoreCase(category, keyword, pageable);
        } else if (category != null) {
            productPage = productRepository
                    .findByCategoryIgnoreCase(category, pageable);
        } else if (keyword != null) {
            productPage = productRepository
                    .findByTitleContainingIgnoreCase(keyword, pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }

        return productPage.map(this::mapToResponse);
    }

    // ✅ Get product by ID
    public ProductResponse getProductById(Long id) {
        return mapToResponse(
            productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"))
        );
    }

    // ✅ Create product (ADMIN)
    public ProductResponse createProduct(
            MultipartFile file,
            String title,
            String description,
            Double price,
            String category,
            Integer stock,
            Double rating
    ) throws IOException {

        // 1. Save file
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path path = Paths.get("uploads/" + fileName);
        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());
;
        // 2. Create product
        Product product = new Product();
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setStock(stock);
        product.setRating(rating);// ✅ IMPORTANT

        product.setImageUrl("uploads/" + fileName);

        Product saved = productRepository.save(product);

        return mapToResponse(saved);
    }
    // ✅ Update product (ADMIN)
    public ProductResponse updateProduct(Long id, Product updated) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setTitle(updated.getTitle());
        product.setDescription(updated.getDescription());
        product.setPrice(updated.getPrice());
        product.setStock(updated.getStock());
        product.setCategory(updated.getCategory());
        product.setImageUrl(updated.getImageUrl());

        return mapToResponse(productRepository.save(product));
    }

    // ✅ Delete product (ADMIN)
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}