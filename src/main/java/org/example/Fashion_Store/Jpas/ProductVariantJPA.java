package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Product;
import org.example.Fashion_Store.Model.ProductVariants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductVariantJPA extends JpaRepository<ProductVariants, Integer> {

    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Product productDetail(@Param("id") int id);


    @Query("SELECT i.img FROM Product p, Image i " +
            "WHERE p.id = :id " +
            "AND i.product.id = :id")
    List<Object[]> productVartantImage(@Param("id") int id); // lấy hình ảnh của sản phẩm được chọn cho detail


    @Query(value = "select s.id, s.size " +
            "from product_variants pv " +
            "join sizes s on s.id = pv.size_id " +
            "where product_id = :id " +
            "group by s.id, s.size", nativeQuery = true)
    List<Object[]> productVariantSize(@Param("id") int id);


    @Query(value = "select c.id, c.color " +
            "from product_variants pv " +
            "join colors c on c.id = pv.color_id " +
            "where product_id = :id " +
            "group by c.id, c.color", nativeQuery = true)
    List<Object[]> productVariantColor1(@Param("id") int id);


    @Query(value = "SELECT TOP 1 WITH TIES * FROM product_variants WHERE product_id = :id ORDER BY id_variants ASC", nativeQuery = true)
    ProductVariants findProductVariantsByIdProduct(@Param("id") int id); // lấy biến thế bằng id sp

    @Query("SELECT  p.id, pv.id, p.name, pv.price, c.name, cl.color, s.size, pv.quantity, p.actived " +
            "FROM Product p " +
            "JOIN p.productVariants pv " +
            "JOIN p.category c " +
            "JOIN pv.color cl " +
            "JOIN pv.size s " +
            "WHERE pv.product.id = :id")
    Page<Object[]> selectAllVariant(@Param("id") int id, Pageable pageable);


    @Query(value = "SELECT TOP 1 p.id, pv.product_id, p.name, pv.price, c.name, cl.color, s.size, pv.quantity, p.actived " +
            "FROM products p " +
            "JOIN product_variants pv ON p.id = pv.product_id " +
            "JOIN categories c ON p.category_id = c.id " +
            "JOIN colors cl ON pv.color_id = cl.id " +
            "JOIN sizes s ON pv.size_id = s.id " +
            "WHERE p.id = :id " +
            "ORDER BY pv.id_variants ASC",
            nativeQuery = true)
    List<Object[]> selectTop1Id(@Param("id") int id);

    // bắt trùng biến thể khi cập nhật
    @Query(value = "SELECT * FROM product_variants WHERE product_id = ?1 AND size_id = ?2 AND color_id = ?3 AND id_variants != ?4", nativeQuery = true)
    List<ProductVariants> findByIdAndProductIdAndSizeAndColor(int product, int size, int color, int id);

    // bắt trùng biến thể khi thêm
    @Query(value = "SELECT * FROM product_variants WHERE product_id = ?1 AND size_id = ?2 AND color_id = ?3", nativeQuery = true)
    List<ProductVariants> findByProductIdAndSizeAndColor(int product, int size, int color);


    //    day la cua hai dang
    @Query(value = "SELECT s.id, s.size FROM product_variants pv " +
            "join sizes s on s.id = pv.size_id " +
            "WHERE pv.product_id = :idProduct " +
            "AND pv.color_id = :id " +
            "group by s.id, s.size",
            nativeQuery = true)
    List<Object[]> productDetail1(@Param("id") int id, @Param("idProduct") int idProduct);


    //    day la cua hai dang
    @Query("SELECT pv FROM ProductVariants pv " +
            "WHERE pv.product.id = :idProduct " +
            "AND pv.color.id = :idColor " +
            "AND pv.size.id = :idSize")
    ProductVariants findProductVAriantByIdPorudtcAndIdColorAndIdSize(@Param("idProduct") int idProduct,
                                                                     @Param("idColor") int idColor,
                                                                     @Param("idSize") int idSize);


}
