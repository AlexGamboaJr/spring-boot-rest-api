package com.alexgamboa.api.service;

import com.alexgamboa.api.dto.ProductRequest;
import com.alexgamboa.api.dto.ProductResponse;
import com.alexgamboa.api.model.Product;
import com.alexgamboa.api.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request, Long ownerId) {
        log.info("Creating product name='{}' ownerId={}", request.name(), ownerId);
        Product product = toEntity(request, ownerId);
        Product saved = productRepository.save(product);
        log.info("Product created successfully id={} name='{}'", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        log.info("Looking up product id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found id={}", id);
                    return new RuntimeException("Product not found");
                });
        return toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        log.info("Fetching all active products");
        List<ProductResponse> products = productRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        log.info("Found {} active products", products.size());
        return products;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwner(Long ownerId) {
        log.info("Fetching products for ownerId={}", ownerId);
        List<ProductResponse> products = productRepository.findByOwnerId(ownerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        log.info("Found {} products for ownerId={}", products.size(), ownerId);
        return products;
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        log.info("Updating product id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found for update id={}", id);
                    return new RuntimeException("Product not found");
                });

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());

        Product updated = productRepository.save(product);
        log.info("Product updated successfully id={}", updated.getId());
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Soft-deleting product id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found for deletion id={}", id);
                    return new RuntimeException("Product not found");
                });
        product.setActive(false);
        productRepository.save(product);
        log.info("Product soft-deleted id={}", id);
    }

    private Product toEntity(ProductRequest request, Long ownerId) {
        return Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .active(true)
                .ownerId(ownerId)
                .build();
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.isActive()
        );
    }
}
