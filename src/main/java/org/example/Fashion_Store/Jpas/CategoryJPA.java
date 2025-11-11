package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryJPA extends JpaRepository<Category, Integer> {
    Page<Category> findAll(Pageable pageable);

    @Query(value = "SELECT * FROM categories WHERE name = ?1", nativeQuery = true)
    List<Category> findByName(String name);

    @Query(value = "SELECT * FROM categories WHERE name = ?1 AND id != ?2", nativeQuery = true)
    List<Category> findByNameAndId(String name, int id);

    @Query(value = """
    SELECT TOP 4 
        c.id,
        c.name,
        c.image,
        c.actived,
        ISNULL(SUM(od.quantity), 0) AS total_sold
    FROM categories c
    JOIN products p ON p.category_id = c.id
    JOIN product_variants pv ON pv.product_id = p.id
    JOIN order_details od ON od.variant_id = pv.id_variants
    GROUP BY c.id, c.name, c.image, c.actived
    ORDER BY total_sold DESC
    """, nativeQuery = true)
    List<Object[]> top4CategoryBySales();

    @Query("SELECT c FROM Category c JOIN Product p ON c.id = p.category.id WHERE p.id = :id")
    Optional<Category> findByProductId(@Param("id") int id);
}
