
package com.example.authentication.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.authentication.entity.Product;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    List<Product> findAllByOwner_Id(Long ownerId);

    Optional<Product> findByIdAndOwner_Id(
            Long id,
            Long ownerId
    );
}
