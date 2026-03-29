package com.devsenior.nflappo.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.devsenior.nflappo.reservation.dto.ProductRequest;
import com.devsenior.nflappo.reservation.dto.ProductResponse;
import com.devsenior.nflappo.reservation.exception.ResourceNotFoundException;
import com.devsenior.nflappo.reservation.model.entity.Product;
import com.devsenior.nflappo.reservation.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductRequest buildRequest(String name, Double price) {
        ProductRequest request = new ProductRequest();
        request.setName(name);
        request.setPrice(price);
        return request;
    }

    @Test
    void findAll_returnsAllProducts() {
        List<Product> products = List.of(
                new Product(1L, "Coffee", 3.5),
                new Product(2L, "Tea", 2.0));
        PageRequest pageable = PageRequest.of(0, 20);
        when(productRepository.findAll(pageable)).thenReturn(new PageImpl<>(products, pageable, products.size()));

        Page<ProductResponse> result = productService.findAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(ProductResponse::getName).containsExactly("Coffee", "Tea");
    }

    @Test
    void findById_existingId_returnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(new Product(1L, "Coffee", 3.5)));

        ProductResponse result = productService.findById(1L);

        assertThat(result.getName()).isEqualTo("Coffee");
    }

    @Test
    void findById_missingId_throwsResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void save_validRequest_returnsSavedProduct() {
        Product saved = new Product(1L, "Coffee", 3.5);
        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductResponse result = productService.save(buildRequest("Coffee", 3.5));

        assertThat(result.getId()).isEqualTo(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void update_existingId_returnsUpdatedProduct() {
        Product existing = new Product(1L, "Coffee", 3.5);
        Product updated = new Product(1L, "Espresso", 4.0);
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(updated);

        ProductResponse result = productService.update(1L, buildRequest("Espresso", 4.0));

        assertThat(result.getName()).isEqualTo("Espresso");
        assertThat(result.getPrice()).isEqualTo(4.0);
    }

    @Test
    void update_missingId_throwsResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.update(99L, buildRequest("X", 1.0)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteById_existingId_callsRepository() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(new Product(1L, "Coffee", 3.5)));

        productService.deleteById(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteById_missingId_throwsResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
