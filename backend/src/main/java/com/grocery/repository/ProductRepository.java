package com.grocery.repository;

import com.grocery.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    Page<Product> findAllByApprovedTrue(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.approved = true " +
           "AND (:query IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "AND (:category IS NULL OR p.category = :category)")
    Page<Product> searchApproved(
        @Param("query") String query,
        @Param("category") String category,
        Pageable pageable
    );
}
