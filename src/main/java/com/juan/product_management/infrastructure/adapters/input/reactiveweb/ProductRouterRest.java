package com.juan.product_management.infrastructure.adapters.input.reactiveweb;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ProductRouterRest {

    @Bean
    public RouterFunction<ServerResponse> routerProductFunction(ProductHandler productHandler) {
        return route(POST("api/v1/products"), productHandler::createProduct)
                .andRoute(GET("api/v1/products"), productHandler::getAllProducts)
                .andRoute(DELETE("api/v1/products/{id}"), productHandler::deleteProductById)
                .andRoute(GET("api/v1/products/{id}"), productHandler::getProductById)
                .andRoute(PATCH("api/v1/products/{id}"), productHandler::patchProduct)
                .andRoute(PUT("api/v1/products/{id}"), productHandler::putProduct);
    }
}
