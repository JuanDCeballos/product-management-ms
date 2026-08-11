package com.juan.product_management.domain.service;

import com.juan.product_management.application.output.ProductOutputPort;
import com.juan.product_management.domain.exceptions.BusinessException;
import com.juan.product_management.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductOutputPort productOutputPort;

    private Product product;
    private final Long ID = 1L;

    @BeforeEach
    void initMocks() {
        product = new Product();
        product.setId(1L);
        product.setName("PC");
        product.setDescription("Gaming PC");
        product.setPrice(new BigDecimal("699"));
        product.setStock(20);
        product.setSku("GP-AJDF-213");
    }

    @Test
    void createProduct() {
        when(productOutputPort.saveProduct(any(Product.class))).thenReturn(Mono.just(product));

        Mono<Product> result = productService.createProduct(product);

        StepVerifier.create(result)
                .assertNext(val -> {
                    assertNotNull(val);
                    assertEquals(product.getName(), val.getName());
                    assertEquals(product.getSku(), val.getSku());
                })
                .verifyComplete();

        verify(productOutputPort, times(1)).saveProduct(any(Product.class));
    }

    //TODO: SOLUCIONAR ERRO DEL TEST
//    @Test
//    void getAll() {
//        when(productOutputPort.getAll()).thenReturn(Flux.just(product));
//
//        Flux<Product> result = productService.getAll();
//
//        StepVerifier.create(result)
//                .assertNext(res -> {
//                    assertNotNull(res);
//                    assertEquals(product.getPrice(), res.getPrice());
//                    assertEquals(product.getDescription(), res.getDescription());
//                })
//                .verifyComplete();
//
//        verify(productOutputPort, times(1)).getAll();
//    }

    @Test
    void deleteProductById() {
        when(productOutputPort.deleteProductById(any(Long.class))).thenReturn(Mono.empty());

        Mono<Void> result = productService.deleteProductById(ID);

        StepVerifier.create(result)
                .verifyComplete();

        verify(productOutputPort, times(1)).deleteProductById(any(Long.class));
    }

    @Test
    void deleteProductByIdException() {
        when(productOutputPort.deleteProductById(null))
                .thenReturn(Mono.error(new IllegalArgumentException("id must not be null.")));

        Mono<Void> result = productService.deleteProductById(null);

        StepVerifier.create(result)
                .verifyError(IllegalArgumentException.class);

        verify(productOutputPort, times(1)).deleteProductById(null);
    }

    @Test
    void getProductById_returnsProduct_whenExists() {
        when(productOutputPort.getProductById(anyLong())).thenReturn(Mono.just(product));

        Mono<Product> result = productService.getProductById(ID);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res);
                    assertEquals(product.getId(), res.getId());
                    assertEquals(product.getStock(), res.getStock());
                })
                .verifyComplete();

        verify(productOutputPort, times(1)).getProductById(ID);
    }

    @Test
    void getProductById_throwsBusinessException_whenPortEmpty() {
        when(productOutputPort.getProductById(anyLong())).thenReturn(Mono.empty());

        Mono<Product> result = productService.getProductById(ID);

        StepVerifier.create(result)
                .verifyError(BusinessException.class);

        verify(productOutputPort, times(1)).getProductById(ID);
    }

    @Test
    void shouldPatchProduct() {
        String description = "Updated description";
        BigDecimal price = new BigDecimal("12.99");
        Integer stock = 67;

        when(productOutputPort.findById(ID)).thenReturn(Mono.just(product));
        when(productOutputPort.saveProduct(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Product> result = productService.patchProduct(ID, description, price, stock);

        StepVerifier.create(result)
                .assertNext(saved -> {
                    assertEquals(description, saved.getDescription());
                    assertEquals(price, saved.getPrice());
                    assertEquals(stock, saved.getStock());
                })
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, times(1)).saveProduct(captor.capture());

        Product saved = captor.getValue();

        assertEquals(description, saved.getDescription());
        assertEquals(price, saved.getPrice());
        assertEquals(stock, saved.getStock());
    }

    @Test
    void patchProduct_shouldReturnError_whenProductIsEmpty() {
        String description = "Updated description";
        BigDecimal price = new BigDecimal("12.99");
        Integer stock = 67;

        when(productOutputPort.findById(ID)).thenReturn(Mono.empty());

        Mono<Product> result =
                productService.patchProduct(ID, description, price, stock);

        StepVerifier.create(result)
                .verifyError(BusinessException.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, never()).saveProduct(any(Product.class));
    }

    @Test
    void patchProduct_shouldUpdateOnlyDescription() {
        String description = "Updated description";

        when(productOutputPort.findById(ID)).thenReturn(Mono.just(product));
        when(productOutputPort.saveProduct(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Product> result = productService.patchProduct(ID, description, null, null);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res);
                    assertEquals(description, res.getDescription());
                    assertEquals(product.getPrice(), res.getPrice());
                    assertEquals(product.getStock(), res.getStock());
                })
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, times(1)).saveProduct(captor.capture());

        Product saved = captor.getValue();
        assertEquals(description, saved.getDescription());
        assertEquals(product.getPrice(), saved.getPrice());
        assertEquals(product.getStock(), saved.getStock());
    }

    @Test
    void patchProduct_shouldUpdateOnlyPrice() {
        BigDecimal price = new BigDecimal("12.99");

        when(productOutputPort.findById(ID)).thenReturn(Mono.just(product));
        when(productOutputPort.saveProduct(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Product> result = productService.patchProduct(ID, null, price, null);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res);
                    assertEquals(product.getDescription(), res.getDescription());
                    assertEquals(price, res.getPrice());
                    assertEquals(product.getStock(), res.getStock());
                })
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, times(1)).saveProduct(captor.capture());

        Product saved = captor.getValue();
        assertEquals(product.getDescription(), saved.getDescription());
        assertEquals(price, saved.getPrice());
        assertEquals(product.getStock(), saved.getStock());
    }

    @Test
    void patchProduct_shouldUpdateOnlyStock() {
        Integer stock = 67;

        when(productOutputPort.findById(ID)).thenReturn(Mono.just(product));
        when(productOutputPort.saveProduct(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Product> result = productService.patchProduct(ID, null, null, stock);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res);
                    assertEquals(product.getDescription(), res.getDescription());
                    assertEquals(product.getPrice(), res.getPrice());
                    assertEquals(stock, res.getStock());
                })
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, times(1)).saveProduct(captor.capture());

        Product saved = captor.getValue();
        assertEquals(product.getDescription(), saved.getDescription());
        assertEquals(product.getPrice(), saved.getPrice());
        assertEquals(stock, saved.getStock());
    }

    @Test
    void patchProduct_shouldUpdateNothing() {
        when(productOutputPort.findById(ID)).thenReturn(Mono.just(product));
        when(productOutputPort.saveProduct(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Product> result = productService.patchProduct(ID, null, null, null);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res);
                    assertEquals(product.getDescription(), res.getDescription());
                    assertEquals(product.getPrice(), res.getPrice());
                    assertEquals(product.getStock(), res.getStock());
                })
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, times(1)).saveProduct(captor.capture());

        Product saved = captor.getValue();
        assertEquals(product.getDescription(), saved.getDescription());
        assertEquals(product.getPrice(), saved.getPrice());
        assertEquals(product.getStock(), saved.getStock());
    }

    @Test
    void putProduct_shouldUpdateExistingProduct() {
        Product updatedProduct = Product.builder()
                .name("UpdatedName")
                .description("UpdatedDescription")
                .price(new BigDecimal("67"))
                .stock(67)
                .sku("Updated-67-67")
                .build();

        when(productOutputPort.findById(ID)).thenReturn(Mono.just(product));
        when(productOutputPort.saveProduct(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Product> result = productService.putProduct(ID, updatedProduct);

        StepVerifier.create(result)
                .assertNext(res -> {
                    assertNotNull(res);
                    assertEquals(ID, res.getId());
                    assertEquals(updatedProduct.getName(), res.getName());
                    assertEquals(updatedProduct.getDescription(), res.getDescription());
                    assertEquals(updatedProduct.getPrice(), res.getPrice());
                    assertEquals(updatedProduct.getStock(), res.getStock());
                    assertEquals(updatedProduct.getSku(), res.getSku());
                })
                .verifyComplete();
    }

    @Test
    void putProduct_shouldThrowException_whenProductNotFound() {
        when(productOutputPort.findById(ID)).thenReturn(Mono.empty());

        Mono<Product> result = productService.putProduct(ID, product);

        StepVerifier.create(result)
                .verifyError(BusinessException.class);

        verify(productOutputPort, times(1)).findById(ID);
        verify(productOutputPort, never()).saveProduct(any(Product.class));
    }
}
