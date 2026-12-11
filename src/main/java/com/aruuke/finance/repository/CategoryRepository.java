package com.aruuke.finance.repository;

import com.aruuke.finance.entity.Category;
import com.aruuke.finance.entity.FinanceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserId(Long userId);

    Optional<Category> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndTypeAndNameIgnoreCase(Long userId, FinanceType type, String name);

    boolean existsByUserIdAndTypeAndNameIgnoreCaseAndIdNot(Long userId, FinanceType type, String name, Long id);
}
