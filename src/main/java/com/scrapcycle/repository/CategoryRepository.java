package com.scrapcycle.repository;

import com.scrapcycle.model.ScrapCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<ScrapCategory, Long> {
    List<ScrapCategory> findByActiveTrueOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
