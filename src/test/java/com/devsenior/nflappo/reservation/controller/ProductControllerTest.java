package com.devsenior.nflappo.reservation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.devsenior.nflappo.reservation.dto.ProductRequest;
import com.devsenior.nflappo.reservation.dto.ProductResponse;
import com.devsenior.nflappo.reservation.exception.ResourceNotFoundException;
import com.devsenior.nflappo.reservation.service.ProductService;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private ProductResponse buildResponse(Long id, String name, Double price) {
        ProductResponse response = new ProductResponse();
        response.setId(id);
        response.setName(name);
        response.setPrice(price);
        return response;
    }

    @Test
    void findAll_returnsPageOfProducts() throws Exception {
        List<ProductResponse> products = List.of(
                buildResponse(1L, "Coffee", 3.5),
                buildResponse(2L, "Tea", 2.0));
        PageRequest pageable = PageRequest.of(0, 20);
        when(productService.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(products, pageable, products.size()));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Coffee"))
                .andExpect(jsonPath("$.content[1].name").value("Tea"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void findById_existingId_returnsProduct() throws Exception {
        when(productService.findById(1L)).thenReturn(buildResponse(1L, "Coffee", 3.5));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coffee"))
                .andExpect(jsonPath("$.price").value(3.5));
    }

    @Test
    void findById_missingId_returns404() throws Exception {
        when(productService.findById(99L)).thenThrow(new ResourceNotFoundException("Product", 99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_validBody_returns201() throws Exception {
        when(productService.save(any(ProductRequest.class))).thenReturn(buildResponse(1L, "Coffee", 3.5));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Coffee", "price": 3.5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Coffee"));
    }

    @Test
    void update_existingId_returns200() throws Exception {
        when(productService.update(eq(1L), any(ProductRequest.class))).thenReturn(buildResponse(1L, "Espresso", 4.0));

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Espresso", "price": 4.0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Espresso"));
    }

    @Test
    void update_missingId_returns404() throws Exception {
        when(productService.update(eq(99L), any(ProductRequest.class)))
                .thenThrow(new ResourceNotFoundException("Product", 99L));

        mockMvc.perform(put("/api/products/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "X", "price": 1.0}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "price": 3.5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists());
    }

    @Test
    void create_nullPrice_returns400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Coffee"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.price").exists());
    }

    @Test
    void delete_existingId_returns204() throws Exception {
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_missingId_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Product", 99L))
                .when(productService).deleteById(99L);

        mockMvc.perform(delete("/api/products/99"))
                .andExpect(status().isNotFound());
    }
}
