package com.juan.product_management.infrastructure.input;

import com.juan.product_management.infrastructure.adapters.input.reactiveweb.ProductHandler;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.ProductRouterRest;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.ApiSuccessResponse;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.ProductRequestDto;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.ProductResponseDto;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.web.reactive.function.server.ServerResponse.status;

import java.math.BigDecimal;

@ContextConfiguration(classes = {ProductRouterRest.class})
@WebFluxTest
class ProductRouterRestTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ProductHandler productHandler;

    private final String PATH = "/api/v1/products";

    @Test
    void createProduct() {
        ProductRequestDto req = ProductRequestDto.builder()
                .name("Keyboard")
                .description("Mechanical keyboard")
                .price(new BigDecimal("99"))
                .stock(6)
                .sku("MECHKEY-67")
                .build();

        ProductResponseDto res = ProductResponseDto.builder()
                .id(1L)
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .stock(req.getStock())
                .sku(req.getSku())
                .build();

        when(productHandler.createProduct(any())).thenReturn(
                status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(new ApiSuccessResponse<>(res))
        );

        webTestClient.post()
                .uri(PATH)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ApiSuccessResponse.class)
                .value(response -> {
                    Assertions.assertThat(response.getData()).isNotNull();
                });
    }
}
