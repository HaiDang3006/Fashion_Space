package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ImageJpa extends JpaRepository<Image, Integer> {

//    @Query("SELECT pv.image FROM ProductVariants pv WHERE pv.product.id = :id")
//    Image findNameByIdProduct(@Param("id") int id);

//    @Query("SELECT pv.image FROM ProductVariants pv WHERE pv.id = :id")
//    Image findNameByIdProVariant(@Param("id") int id);

    @Query(value = "SELECT TOP 1 * FROM images WHERE product_id = :id ORDER BY id ASC", nativeQuery = true)
    Image findByProductIdTop1(@Param("id") int id); // lấy hình ảnh đầu tiên của sản phẩm được truyền vào trong bảng image

    @Query(value = "SELECT * FROM images WHERE product_id = :id", nativeQuery = true)
    List<Image> findByProductId(@Param("id") int id);
}
