package com.devsenior.nflappo.reservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.devsenior.nflappo.reservation.model.entity.Product;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void save_persistsProduct() {
        Product product = new Product(null, "Coffee", 3.5);

        Product saved = productRepository.save(product);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Coffee");
        assertThat(saved.getPrice()).isEqualTo(3.5);
    }

    @Test
    void findById_existingId_returnsProduct() {
        Product saved = productRepository.save(new Product(null, "Tea", 2.0));

        Optional<Product> found = productRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Tea");
    }

    @Test
    void findById_missingId_returnsEmpty() {
        Optional<Product> found = productRepository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsAllPersistedProducts() {
        productRepository.save(new Product(null, "Coffee", 3.5));
        productRepository.save(new Product(null, "Tea", 2.0));

        List<Product> products = productRepository.findAll();

        assertThat(products).hasSize(2);
    }

    @Test
    void deleteById_removesProduct() {
        Product saved = productRepository.save(new Product(null, "Coffee", 3.5));

        productRepository.deleteById(saved.getId());

        assertThat(productRepository.findById(saved.getId())).isEmpty();
    }
}
