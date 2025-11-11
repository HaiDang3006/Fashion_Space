package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductJPA extends JpaRepository<Product, Integer> {

    @Query("SELECT p.id, i.img, p.name, pv.price, pv.id, pv.color.id, pv.size.id, pv.size.size, pv.color.color  " +
            "FROM Product p, ProductVariants pv, Image i " +
            "WHERE p.id = pv.product.id " +
            "AND p.id = i.product.id " +
            "AND p.actived = true " +
            "AND pv.actived = true " +
            "AND pv.id = (SELECT MIN(pv2.id) FROM ProductVariants pv2 WHERE pv2.product.id = p.id) " +
            "AND i.id = (SELECT MIN(i.id) FROM Image i WHERE i.product.id = p.id) " +
            "ORDER BY p.id DESC")
    Page<Object[]> listProductViewClientCart(Pageable pageable); // List phải sử dụng Object bởi  vì đang truy vấn 2 đối tu

    @Query(
            value = "EXEC sp_personalizationProductHome " +
                    "@UserId = ?1, " +
                    "@Name = ?2, " +
                    "@CategoryId = ?3, " +
                    "@ColorId = ?4, " +
                    "@SizeId = ?5, " +
                    "@FirstPrice = ?6, " +
                    "@LastPrice = ?7, " +
                    "@PageNumber = ?8, " +
                    "@PageSize = ?9",
            nativeQuery = true
    )
    List<Object[]> listProductViewClient(
            Integer userId,
            String name,
            Integer categoryId,
            Integer colorId,
            Integer sizeId,
            Integer firstPrice,
            Integer lastPrice,
            Integer pageNumber,
            Integer pageSize
    );


    // Dùng cho trang danh sách sản phẩm bên ADMINsss
    @Query("SELECT pv.id, p.name, pv.price, c.name, cl.color, s.size, pv.quantity, p.actived, p.id, i.img " +
            "FROM Product p " +
            "JOIN p.productVariants pv " +
            "JOIN p.category c " +
            "JOIN pv.color cl " +
            "JOIN pv.size s " +
            "JOIN p.images i " +
            "WHERE pv.id = (SELECT MIN(pv2.id) FROM ProductVariants pv2 WHERE pv2.product.id = p.id) " +
            "AND i.id = (SELECT MIN(i.id) FROM Image i WHERE i.product.id = p.id) " +
            "ORDER BY p.id DESC")
    Page<Object[]> listProduct(Pageable pageable);

    @Query(value = "SELECT * FROM products WHERE name= ?1", nativeQuery = true)
    public List<Product> findByName(String name);

    @Query(value = "SELECT * FROM products WHERE name= ?1 AND id != ?2", nativeQuery = true)
    public List<Product> findByNameAndId(String name, int id);

    // tìm sản phẩm theo id
    Product findById(int id);

    @Query(value = """
                SELECT TOP 8 
                    p.id, 
                    i.img, 
                    p.name, 
                    pv.price, 
                    pv.id_variants AS variantId,
                    pv.color_id AS colorId, 
                    pv.size_id AS sizeId, 
                    s.size, 
                    c.color, 
                    SUM(od.quantity) AS total_sold
                FROM order_details od
                JOIN product_variants pv ON od.variant_id = pv.id_variants
                JOIN products p ON pv.product_id = p.id
                JOIN images i ON i.product_id = p.id
                JOIN sizes s ON pv.size_id = s.id
                JOIN colors c ON pv.color_id = c.id
                WHERE p.actived = 1 AND pv.actived = 1
                  AND i.id = (SELECT MIN(i2.id) FROM images i2 WHERE i2.product_id = p.id)
                GROUP BY 
                    p.id, i.img, p.name, pv.price, pv.id_variants, 
                    pv.color_id, pv.size_id, s.size, c.color
                ORDER BY total_sold DESC
            """, nativeQuery = true)
    List<Object[]> top8BestSellingProducts();

    @Query(value = """
            SELECT TOP 28
                p.id, 
                i.img, 
                p.name, 
                pv.price, 
                pv.id_variants AS variantId,
                pv.color_id AS colorId, 
                pv.size_id AS sizeId, 
                s.size, 
                c.color, 
                SUM(od.quantity) AS total_sold
            FROM order_details od
            JOIN product_variants pv ON od.variant_id = pv.id_variants
            JOIN products p ON pv.product_id = p.id
            JOIN images i ON i.product_id = p.id
            JOIN sizes s ON pv.size_id = s.id
            JOIN colors c ON pv.color_id = c.id
            WHERE p.actived = 1 AND pv.actived = 1
              AND i.id = (SELECT MIN(i2.id) FROM images i2 WHERE i2.product_id = p.id)
            GROUP BY 
                p.id, i.img, p.name, pv.price, pv.id_variants, 
                pv.color_id, pv.size_id, s.size, c.color
            ORDER BY total_sold DESC
            """, nativeQuery = true)
    List<Object[]> findTop28BestSellingProducts();


    @Query(value = """
            SELECT COUNT(DISTINCT p.id)
            FROM order_details od
            JOIN product_variants pv ON od.variant_id = pv.id_variants
            JOIN products p ON pv.product_id = p.id
            WHERE p.actived = 1 AND pv.actived = 1
            """, nativeQuery = true)
    int countBestSellingProducts();


    @Query("SELECT p.id, i.img, p.name, pv.price, pv.id, pv.color.id, pv.size.id, pv.size.size, pv.color.color  " +
            "FROM Product p, ProductVariants pv, Image i " +
            "WHERE p.id = pv.product.id " +
            "AND p.id = i.product.id " +
            "AND p.actived = true " +
            "AND pv.actived = true " +
            "AND pv.id = (SELECT MIN(pv2.id) FROM ProductVariants pv2 WHERE pv2.product.id = p.id) " +
            "AND i.id = (SELECT MIN(i.id) FROM Image i WHERE i.product.id = p.id) " +
            "AND p.category.id = :id " +
            "ORDER BY p.id DESC")
    List<Object[]> listProductBycate(@Param("id") int id);

    @Query(value = """
        SELECT 
            p.id, 
            i.img, 
            p.name, 
            pv.price, 
            pv.id_variants AS variantId, 
            pv.color_id AS colorId, 
            pv.size_id AS sizeId, 
            s.size, 
            c.color
        FROM products p
        JOIN product_variants pv ON pv.product_id = p.id AND pv.actived = 1
        JOIN sizes s ON pv.size_id = s.id
        JOIN colors c ON pv.color_id = c.id
        JOIN images i ON i.product_id = p.id AND i.id = (SELECT MIN(i2.id) FROM images i2 WHERE i2.product_id = p.id)
        WHERE p.actived = 1
        ORDER BY NEWID()
        OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY
        """, nativeQuery = true)
    List<Object[]> findAllProductsPaginatedRandom(
            @Param("offset") int offset,
            @Param("size") int size
    );


    @Query(value = "SELECT COUNT(*) FROM products WHERE actived = 1", nativeQuery = true)
    int countAllActiveProducts();


}
