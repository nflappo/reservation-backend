package com.devsenior.nflappo.reservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.nflappo.reservation.model.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}
