
package com.example.authentication.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.authentication.dto.ProductRequest;
import com.example.authentication.dto.ProductResponse;
import com.example.authentication.entity.Product;
import com.example.authentication.entity.User;
import com.example.authentication.repository.ProductRepository;
import com.example.authentication.repository.UserRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"
                        )
                );
    }

    private Product getOwnedProduct(Long id, Long ownerId) {
        return productRepository
                .findByIdAndOwner_Id(id, ownerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found"
                        )
                );
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                product.getOwner().getId()
        );
    }

    // CREATE
    public ProductResponse createProduct(
            ProductRequest request,
            String email
    ) {
        User owner = getAuthenticatedUser(email);

        Product product = new Product(
                request.name().trim(),
                request.price(),
                request.description(),
                owner
        );

        return toResponse(productRepository.save(product));
    }

    // READ ALL: only the authenticated user's products
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(String email) {
        User owner = getAuthenticatedUser(email);

        return productRepository
                .findAllByOwner_Id(owner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // READ ONE: verify ownership
    @Transactional(readOnly = true)
    public ProductResponse getProductById(
            Long id,
            String email
    ) {
        User owner = getAuthenticatedUser(email);

        Product product = getOwnedProduct(id, owner.getId());

        return toResponse(product);
    }

    // UPDATE: update only an owned product
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request,
            String email
    ) {
        User owner = getAuthenticatedUser(email);

        Product product = getOwnedProduct(id, owner.getId());

        product.setName(request.name().trim());
        product.setPrice(request.price());
        product.setDescription(request.description());

        return toResponse(productRepository.save(product));
    }

    // DELETE: delete only an owned product
    public void deleteProduct(Long id, String email) {
        User owner = getAuthenticatedUser(email);

        Product product = getOwnedProduct(id, owner.getId());

        productRepository.delete(product);
    }
}
