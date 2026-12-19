package com.retailops.product.service;


import com.retailops.common.exception.DuplicateSkuException;
import com.retailops.common.exception.InsufficientStockException;
import com.retailops.common.exception.ProductNotFoundException;
import com.retailops.product.dto.CreateProductRequest;
import com.retailops.product.dto.ProductResponse;
import com.retailops.product.entity.Product;
import com.retailops.product.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(CreateProductRequest request) {


        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateSkuException(
                    "Product with SKU " + request.getSku() + " already exists"
            );
        }

        Product product = new Product();

        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());

        Product savedProduct = productRepository.save(product);

        ProductResponse response = new ProductResponse();

        response.setId(savedProduct.getId());
        response.setName(savedProduct.getName());
        response.setSku(savedProduct.getSku());
        response.setPrice(savedProduct.getPrice());
        response.setQuantity(savedProduct.getQuantity());

        return response;
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {

        return productRepository.findAll(pageable)
                .map(product -> {
                    ProductResponse response = new ProductResponse();

                    response.setId(product.getId());
                    response.setName(product.getName());
                    response.setSku(product.getSku());
                    response.setPrice(product.getPrice());
                    response.setQuantity(product.getQuantity());

                    return response;
                });
    }


    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .filter(Product::getActive)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setSku(product.getSku());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());

        return response;
    }

    @CacheEvict(value = "products", key = "#id")
    public ProductResponse updateProduct(Long id, CreateProductRequest request) {

        Product existingProduct = productRepository.findById(id)
                .filter(Product::getActive)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        if (productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
            throw new DuplicateSkuException(
                    "Product with SKU " + request.getSku() + " already exists"
            );
        }

        existingProduct.setName(request.getName());
        existingProduct.setSku(request.getSku());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setQuantity(request.getQuantity());

        Product updatedProduct = productRepository.save(existingProduct);

        ProductResponse response = new ProductResponse();

        response.setId(updatedProduct.getId());
        response.setName(updatedProduct.getName());
        response.setSku(updatedProduct.getSku());
        response.setPrice(updatedProduct.getPrice());
        response.setQuantity(updatedProduct.getQuantity());

        return response;
    }

    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));


        product.setActive(false);
        productRepository.save(product);
    }

    public Page<ProductResponse> searchProductsByName(
            String name, Pageable pageable) {

        return productRepository
                .findByNameContainingIgnoreCase(name, pageable)
                .map(product -> {
                    ProductResponse response = new ProductResponse();

                    response.setId(product.getId());
                    response.setName(product.getName());
                    response.setSku(product.getSku());
                    response.setPrice(product.getPrice());
                    response.setQuantity(product.getQuantity());

                    return response;
                });
    }

    public Page<ProductResponse> searchProductsBySku(
            String sku, Pageable pageable) {

        return productRepository
                .findBySkuContainingIgnoreCase(sku, pageable)
                .map(product -> {
                    ProductResponse response = new ProductResponse();

                    response.setId(product.getId());
                    response.setName(product.getName());
                    response.setSku(product.getSku());
                    response.setPrice(product.getPrice());
                    response.setQuantity(product.getQuantity());

                    return response;
                });
    }


    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductResponse addStock(Long id, Integer quantity) {

        Product product = productRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        if (!product.getActive()) {
            throw new ProductNotFoundException(
                    "Product is not available: " + product.getName()
            );
        }

        product.setQuantity(product.getQuantity() + quantity);

        Product updatedProduct = productRepository.save(product);

        ProductResponse response = new ProductResponse();

        response.setId(updatedProduct.getId());
        response.setName(updatedProduct.getName());
        response.setSku(updatedProduct.getSku());
        response.setPrice(updatedProduct.getPrice());
        response.setQuantity(updatedProduct.getQuantity());

        return response;
    }

    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductResponse reduceStock(Long id, Integer quantity) {

        Product product = productRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        if (!product.getActive()) {
            throw new ProductNotFoundException(
                    "Product is not available: " + product.getName()
            );
        }

        if (product.getQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock available"
            );
        }

        product.setQuantity(product.getQuantity() - quantity);

        Product updatedProduct = productRepository.save(product);

        ProductResponse response = new ProductResponse();

        response.setId(updatedProduct.getId());
        response.setName(updatedProduct.getName());
        response.setSku(updatedProduct.getSku());
        response.setPrice(updatedProduct.getPrice());
        response.setQuantity(updatedProduct.getQuantity());

        return response;
    }
}
