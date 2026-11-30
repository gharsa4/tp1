
package com.example.backend;

import com.example.backend.model.Product;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidProduct() {
        Product product = new Product();
        product.setName("Clavier");
        product.setPrice(45);
        product.setDescription("Clavier USB");

        assertTrue(validator.validate(product).isEmpty());
    }

    @Test
    void shouldRejectBlankName() {
        Product product = new Product();
        product.setName(" ");
        product.setPrice(45);

        assertFalse(validator.validate(product).isEmpty());
    }

    @Test
    void shouldRejectNegativePrice() {
        Product product = new Product();
        product.setName("Clavier");
        product.setPrice(-10);

        assertFalse(validator.validate(product).isEmpty());
    }

    @Test
    void shouldAcceptZeroPrice() {
        Product product = new Product();
        product.setName("Clavier");
        product.setPrice(0);

        assertTrue(validator.validate(product).isEmpty());
    }
}

