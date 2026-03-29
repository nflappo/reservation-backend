package com.devsenior.nflappo.reservation.service;

import com.devsenior.nflappo.reservation.dto.ProductRequest;
import com.devsenior.nflappo.reservation.dto.ProductResponse;
import com.devsenior.nflappo.reservation.exception.ResourceNotFoundException;
import com.devsenior.nflappo.reservation.model.entity.Product;
import com.devsenior.nflappo.reservation.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductResponse::from);
    }

    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return ProductResponse.from(product);
    }

    public ProductResponse save(ProductRequest request) {
        Product product = new Product(null, request.getName(), request.getPrice());
        return ProductResponse.from(productRepository.save(product));
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        existing.setName(request.getName());
        existing.setPrice(request.getPrice());
        return ProductResponse.from(productRepository.save(existing));
    }

    public void deleteById(Long id) {
        productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        productRepository.deleteById(id);
    }
}
