package com.alexgamboa.api.service;

import com.alexgamboa.api.dto.ProductRequest;
import com.alexgamboa.api.dto.ProductResponse;
import com.alexgamboa.api.model.Product;
import com.alexgamboa.api.repository.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    @DisplayName("Should create product successfully")
    void testCreateProduct_success() {
        ProductRequest request = new ProductRequest("Notebook", "Dell XPS 13", new BigDecimal("4999.99"), 10);

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(1L);
            return product;
        });

        ProductResponse response = productService.create(request, 1L);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Notebook");
        assertThat(response.price()).isEqualByComparingTo("4999.99");
        assertThat(response.active()).isTrue();

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should find product by ID successfully")
    void testFindById_success() {
        Product product = Product.builder()
                .id(1L)
                .name("Mouse")
                .description("Wireless")
                .price(new BigDecimal("199.90"))
                .stock(50)
                .active(true)
                .ownerId(1L)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.findById(1L);

        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Mouse");
        assertThat(response.stock()).isEqualTo(50);
    }

    @Test
    @DisplayName("Should throw RuntimeException when product not found")
    void testFindById_notFound_throwsException() {
        when(productRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Product not found");
    }

    @Test
    @DisplayName("Should return only active products")
    void testFindAll_returnsOnlyActive() {
        List<Product> activeProducts = List.of(
                Product.builder().id(1L).name("Teclado").description("USB").price(new BigDecimal("150.00")).stock(20).active(true).build(),
                Product.builder().id(2L).name("Monitor").description("24 pol").price(new BigDecimal("1200.00")).stock(5).active(true).build()
        );

        when(productRepository.findByActiveTrue()).thenReturn(activeProducts);

        List<ProductResponse> responses = productService.findAll();

        assertThat(responses).hasSize(2);
        assertThat(responses).allMatch(ProductResponse::active);
    }

    @Test
    @DisplayName("Should soft-delete product by marking as inactive")
    void testDelete_marksProductInactive() {
        Product product = Product.builder()
                .id(1L)
                .name("Headset")
                .description("Gamer")
                .price(new BigDecimal("299.00"))
                .stock(15)
                .active(true)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        productService.delete(1L);

        assertThat(product.isActive()).isFalse();
        verify(productRepository, times(1)).save(product);
    }
}
