package com.alexgamboa.api.service;

import com.alexgamboa.api.dto.ProductRequest;
import com.alexgamboa.api.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse create(ProductRequest request, Long ownerId);

    ProductResponse findById(Long id);

    List<ProductResponse> findAll();

    List<ProductResponse> findByOwner(Long ownerId);

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);
}
