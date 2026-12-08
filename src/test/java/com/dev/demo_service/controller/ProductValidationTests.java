package com.dev.demo_service.controller;

import com.dev.demo_service.entity.Product;
import com.dev.demo_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void rejectsProductWithBlankName() throws Exception {
        String invalidProduct = """
                {
                    "name": "",
                    "description": "A test product",
                    "price": 10.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("Product name is required"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithNullName() throws Exception {
        String invalidProduct = """
                {
                    "description": "A test product",
                    "price": 10.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("Product name is required"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithWhitespaceOnlyName() throws Exception {
        String invalidProduct = """
                {
                    "name": "   ",
                    "description": "A test product",
                    "price": 10.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("Product name is required"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithNameExceeding255Characters() throws Exception {
        String longName = "a".repeat(256);
        String invalidProduct = String.format("""
                {
                    "name": "%s",
                    "description": "A test product",
                    "price": 10.00,
                    "quantity": 5
                }
                """, longName);

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("Product name cannot exceed 255 characters"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithDescriptionExceeding1000Characters() throws Exception {
        String longDescription = "a".repeat(1001);
        String invalidProduct = String.format("""
                {
                    "name": "Test Product",
                    "description": "%s",
                    "price": 10.00,
                    "quantity": 5
                }
                """, longDescription);

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("description"))
                .andExpect(jsonPath("$.errors[0].message").value("Description cannot exceed 1000 characters"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithNullPrice() throws Exception {
        String invalidProduct = """
                {
                    "name": "Test Product",
                    "description": "A test product",
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("price"))
                .andExpect(jsonPath("$.errors[0].message").value("Price is required"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithNegativePrice() throws Exception {
        String invalidProduct = """
                {
                    "name": "Test Product",
                    "description": "A test product",
                    "price": -10.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("price"))
                .andExpect(jsonPath("$.errors[0].message").value("Price must be greater than or equal to 0"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithPriceTooManyDecimalPlaces() throws Exception {
        String invalidProduct = """
                {
                    "name": "Test Product",
                    "description": "A test product",
                    "price": 10.999,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("price"))
                .andExpect(jsonPath("$.errors[0].message").value("Price must have at most 10 integer digits and 2 decimal places"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithNegativeQuantity() throws Exception {
        String invalidProduct = """
                {
                    "name": "Test Product",
                    "description": "A test product",
                    "price": 10.00,
                    "quantity": -5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("quantity"))
                .andExpect(jsonPath("$.errors[0].message").value("Quantity must be greater than or equal to 0"));

        verify(productService, never()).create(any());
    }

    @Test
    void rejectsProductWithMultipleValidationErrors() throws Exception {
        String invalidProduct = """
                {
                    "name": "",
                    "description": "A test product",
                    "price": -10.00,
                    "quantity": -5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(3));

        verify(productService, never()).create(any());
    }

    @Test
    void acceptsValidProduct() throws Exception {
        Product validProduct = new Product("Test Product", "A valid product",
                new BigDecimal("10.00"), 5);
        validProduct.setId(1L);

        when(productService.create(any(Product.class))).thenReturn(validProduct);

        String validProductJson = """
                {
                    "name": "Test Product",
                    "description": "A valid product",
                    "price": 10.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(validProductJson)
)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).create(any(Product.class));
    }

    @Test
    void acceptsProductWithZeroPrice() throws Exception {
        Product validProduct = new Product("Free Product", "A free product",
                new BigDecimal("0.00"), 5);
        validProduct.setId(1L);

        when(productService.create(any(Product.class))).thenReturn(validProduct);

        String validProductJson = """
                {
                    "name": "Free Product",
                    "description": "A free product",
                    "price": 0.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(validProductJson)
)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(0.00));

        verify(productService).create(any(Product.class));
    }

    @Test
    void acceptsProductWithZeroQuantity() throws Exception {
        Product validProduct = new Product("Out of Stock", "Currently out of stock",
                new BigDecimal("10.00"), 0);
        validProduct.setId(1L);

        when(productService.create(any(Product.class))).thenReturn(validProduct);

        String validProductJson = """
                {
                    "name": "Out of Stock",
                    "description": "Currently out of stock",
                    "price": 10.00,
                    "quantity": 0
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(validProductJson)
)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(0));

        verify(productService).create(any(Product.class));
    }

    @Test
    void acceptsProductWithNullDescription() throws Exception {
        Product validProduct = new Product("Test Product", null,
                new BigDecimal("10.00"), 5);
        validProduct.setId(1L);

        when(productService.create(any(Product.class))).thenReturn(validProduct);

        String validProductJson = """
                {
                    "name": "Test Product",
                    "price": 10.00,
                    "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(APPLICATION_JSON)
                        .content(validProductJson)
)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).create(any(Product.class));
    }

    @Test
    void validatesUpdateEndpoint() throws Exception {
        String invalidProduct = """
                {
                    "name": "",
                    "description": "Updated product",
                    "price": -5.00,
                    "quantity": 10
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(APPLICATION_JSON)
                        .content(invalidProduct)
)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());

        verify(productService, never()).update(any(), any());
    }
}
