package com.devsenior.nflappo.reservation.dto;

import com.devsenior.nflappo.reservation.model.entity.Product;
import lombok.Data;

@Data
public class ProductResponse {
    private Long id;
    private String name;
    private Double price;

    public static ProductResponse from(Product product) {
        ProductResponse response = new ProductResponse();
        response.id = product.getId();
        response.name = product.getName();
        response.price = product.getPrice();
        return response;
    }
}
