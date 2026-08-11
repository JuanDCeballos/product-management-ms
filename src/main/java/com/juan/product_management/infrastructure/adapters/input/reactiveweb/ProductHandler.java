package com.juan.product_management.infrastructure.adapters.input.reactiveweb;

import com.juan.product_management.application.input.*;
import com.juan.product_management.domain.model.PaginationParams;
import com.juan.product_management.domain.model.Product;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.ApiSuccessResponse;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.PaginatedResponseDto;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.PatchProductRequestDto;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.ProductRequestDto;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.ProductResponseDto;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.mapper.ProductInputMapper;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.status;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductHandler {

    private final ValidationService validationService;
    private final ProductInputMapper mapper;
    private final CreateProductUseCase createProductUseCase;
    private final GetAllProductsUseCase getAllProductsUseCase;
    private final DeleteProductByIdUseCase deleteProductByIdUseCase;
    private final GetProductByIdUseCase getProductByIdUseCase;
    private final PatchProductUseCase patchProductUseCase;
    private final PutProductUseCase putProductUseCase;

    public Mono<ServerResponse> createProduct(ServerRequest request) {
        return request.bodyToMono(ProductRequestDto.class)
                .flatMap(validationService::validateObject)
                .doOnNext(req ->
                        log.info("Request {}", req.toString()))
                .map(mapper::toProduct)
                .flatMap(createProductUseCase::createProduct)
                .doOnNext(savedProduct ->
                        log.info("Saved {}", savedProduct))
                .map(mapper::toProductResponse)
                .flatMap(savedProduct ->
                        status(201)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(new ApiSuccessResponse<>(savedProduct)));
    }

    public Mono<ServerResponse> getAllProducts(ServerRequest request) {
        var params = new PaginationParams(
                request.queryParam("page").map(Integer::parseInt).orElse(0),
                request.queryParam("size").map(Integer::parseInt).orElse(10)
        );
        params.validate();

        return getAllProductsUseCase.getAll(params.getPage(), params.getSize())
                .map(page -> PaginatedResponseDto.<ProductResponseDto>builder()
                        .data(page.getContent().stream().map(mapper::toProductResponse).toList())
                        .page(page.getNumber())
                        .size(page.getSize())
                        .totalElements(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    public Mono<ServerResponse> deleteProductById(ServerRequest request) {
        Long productId = Long.valueOf(request.pathVariable("id"));

        return deleteProductByIdUseCase.deleteProductById(productId)
                .then(ServerResponse.noContent().build());
    }

    public Mono<ServerResponse> getProductById(ServerRequest request) {
        Long productId = Long.valueOf(request.pathVariable("id"));

        return getProductByIdUseCase.getProductById(productId)
                .map(mapper::toProductResponse)
                .flatMap(product ->
                        status(200)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(new ApiSuccessResponse<>(product)));
    }

    public Mono<ServerResponse> patchProduct(ServerRequest request) {
        Long productId = Long.valueOf(request.pathVariable("id"));

        return request.bodyToMono(PatchProductRequestDto.class)
                .flatMap(validationService::validateObject)
                .doOnNext(req ->
                        log.info("Request {}", req.toString()))
                .flatMap(product ->
                        patchProductUseCase.patchProduct(
                                productId, product.getDescription(), product.getPrice(), product.getStock()))
                .doOnNext(patchProduct ->
                        log.info("Patch product {}", patchProduct.toBuilder()))
                .map(mapper::toProductResponse)
                .flatMap(patchProduct ->
                        status(200)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(new ApiSuccessResponse<>(patchProduct)));
    }

    public Mono<ServerResponse> putProduct(ServerRequest request) {
        Long productId = Long.valueOf(request.pathVariable("id"));

        return request.bodyToMono(ProductRequestDto.class)
                .flatMap(validationService::validateObject)
                .doOnNext(req ->
                        log.info("Request {}", req.toString()))
                .map(mapper::toProduct)
                .flatMap(product ->
                        putProductUseCase.putProduct(productId, product))
                .doOnNext(putProduct ->
                        log.info("Put product {}", putProduct.toString()))
                .map(mapper::toProductResponse)
                .flatMap(putProduct ->
                        status(200)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(new ApiSuccessResponse<>(putProduct)));
    }
}
