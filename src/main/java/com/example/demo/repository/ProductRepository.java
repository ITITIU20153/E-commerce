package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ProductEntity;
import com.example.demo.enums.ProductStatusEnum;

@Repository 
public interface ProductRepository extends JpaRepository<ProductEntity,Long> {
    Optional<ProductEntity> findById(Long id);

    @Query(" Select p From ProductEntity p where p.status = :status ")
    Optional<List<ProductEntity>> findProductsByActiveStatus(@Param("status") ProductStatusEnum status);
}
