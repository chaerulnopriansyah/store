package com.project.product.repository;

import com.project.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    //SELECT * FROM category where name = ?
    Optional<Category> findByName(String name);
    boolean existsByNameIgnoreCase(String name);
}
