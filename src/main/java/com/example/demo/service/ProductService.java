package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.example.demo.dtos.request.ProductRequest;
import com.example.demo.dtos.response.ProductResponse;
import com.example.demo.entity.ProductEntity;
import com.example.demo.enums.ErrorCodeEnum;
import com.example.demo.enums.ProductStatusEnum;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.ProductRepository;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;

@Service
public class ProductService {
    private ProductRepository productRepository;
    private IMap<String,List<ProductResponse>> productMap;
    private IMap<String,List<ProductResponse>> productACTIVEMap;

    public ProductService(ProductRepository productRepository,HazelcastInstance hazelcastInstance) {
        this.productRepository = productRepository;
        this.productMap = hazelcastInstance.getMap("productList-cache");
        this.productACTIVEMap = hazelcastInstance.getMap("productACTIVEList-cache");
    }

    public ProductResponse findProductById(Long id) {
        ProductEntity p = productRepository.findById(id).orElseThrow(
            () -> new NotFoundException(ErrorCodeEnum.PRODUCT_NOT_FOUND));
        return toResponse(p);
    }

    public  List<ProductResponse> findProductsByStatusACTIVE() {
        String Key = "PRODUCTS-ACTIVE-ALL";
        List<ProductResponse> responseCache = productACTIVEMap.get(Key);
        if (responseCache != null) {
            return responseCache;
        }
        List<ProductEntity> products = productRepository.findProductsByActiveStatus(ProductStatusEnum.ACTIVE).
            orElseThrow(() -> new NotFoundException(ErrorCodeEnum.PRODUCT_NOT_FOUND));
        List<ProductResponse> responses = toResponses(products);
        productACTIVEMap.put(Key, responses);
        return  responses;
    }

    public  List<ProductResponse> findAllProducts() {
        String key = "ALL";
        List<ProductResponse> cachedProducts = productMap.get(key);

        if (cachedProducts != null) {
            System.out.println("CACHE HIT - Lay tu Hazelcast");
            return cachedProducts;
        }

        System.out.println("CACHE MISS - Query PostgreSQL");

        List<ProductEntity> products = productRepository.findAll();
        System.out.println("product find all "+products);
        List<ProductResponse> responses = toResponses(products);

        productMap.put(key, responses);

        return responses;
    }

    public ProductResponse saveProduct(ProductRequest productRequest) {
        ProductEntity product = new ProductEntity();
        product = productRepository.save(toEntity(productRequest));
        return toResponse(product);
    }

    private ProductEntity toEntity(ProductRequest p) {
        return new ProductEntity(
            p.getProductName(), 
            p.getProductDescription(), 
            p.getPrice(), 
            p.getStockQuantity(), 
            p.getStatus()
            );
    }

    private ProductResponse toResponse(ProductEntity p) {
        ProductResponse response = new ProductResponse();
        response.setProductName(p.getProductName());
        response.setProductDescription(p.getProductDescription());
        response.setPrice(p.getPrice());
        response.setStockQuantity(p.getStockQuantity());
        response.setStatus(p.getStatus());
        return response;
    }

    private List<ProductResponse> toResponses(List<ProductEntity> products) {
        List<ProductResponse> responses = new ArrayList<>();
        ProductResponse response = new ProductResponse();
        for (ProductEntity p: products) {
            response.setProductName(p.getProductName());
            response.setProductDescription(p.getProductDescription());
            response.setPrice(p.getPrice());
            response.setStockQuantity(p.getStockQuantity());
            response.setStatus(p.getStatus());
            responses.add(response);
        }
        return responses;
    }
}