package com.fashionstore.product;

import com.fashionstore.product.dto.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository repository;
    private final ProductImageStorageService imageStorageService;

    public ProductResponse create(ProductRequest request) {
        return create(request, null);
    }

    public ProductResponse create(ProductRequest request, MultipartFile imageFile) {
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setActive(request.getActive() == null || request.getActive());
        String storedImageUrl = imageStorageService.store(imageFile);
        product.setImageUrl(storedImageUrl != null ? storedImageUrl : request.getImageUrl());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        repository.save(product);
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listActive(String search, String category, String sort) {
        return repository.findByActiveTrueOrderByIdDesc()
                .stream()
                .filter(product -> matchesSearch(product, search))
                .filter(product -> matchesCategory(product, category))
                .sorted(resolveSort(sort))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> listCategories() {
        return repository.findByActiveTrue()
                .stream()
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(category -> !category.isEmpty())
                .distinct()
                .sorted(String::compareToIgnoreCase)
                .toList();
    }

    private boolean matchesSearch(Product product, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        String query = search.toLowerCase(Locale.ROOT).trim();
        return containsIgnoreCase(product.getName(), query)
                || containsIgnoreCase(product.getDescription(), query)
                || containsIgnoreCase(product.getCategory(), query);
    }

    private boolean matchesCategory(Product product, String category) {
        if (category == null || category.isBlank()) {
            return true;
        }

        if (product.getCategory() == null) {
            return false;
        }

        return product.getCategory().equalsIgnoreCase(category.trim());
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private Comparator<Product> resolveSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Comparator.comparing(Product::getId).reversed();
        }

        return switch (sort.toLowerCase(Locale.ROOT)) {
            case "price-asc" -> Comparator.comparing(Product::getPrice);
            case "price-desc" -> Comparator.comparing(Product::getPrice).reversed();
            case "name-asc" -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
            case "name-desc" -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER).reversed();
            default -> Comparator.comparing(Product::getId).reversed();
        };
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.isActive(),
                product.getImageUrl(),
                product.getDescription(),
                product.getCategory()
        );
    }
}
