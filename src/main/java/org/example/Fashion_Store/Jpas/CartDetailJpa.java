package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Cart_Details;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CartDetailJpa extends JpaRepository<Cart_Details, Integer> {

    // lấy sản phẩm variant của 1 người dùng để đổ lên giỏ hàng
    @Query("SELECT cd.id, p.id, p.name, pv.price, pv.quantity, cd.quantity, c.color, s.size, pv.id " +
            "FROM Cart_Details cd " +
            "JOIN cd.productVariant pv " +
            "JOIN pv.product p " +
            "LEFT JOIN pv.color c " +
            "LEFT JOIN pv.size s " +
            "WHERE cd.user.id = :userId")
    List<Object[]> findCartDetailsByUserAndProduct(@Param("userId") int userId);


    @Query(value = "SELECT * FROM cart_details WHERE product_variant_id = ?1 and user_id = ?2", nativeQuery = true)
    Cart_Details findCartByProductVariant(int id, int userId);


// Đinh Phước Thành
    @Query("SELECT a.id, a.createDate, a.payments_status FROM Order a WHERE a.user.id = :userId ORDER BY a.id DESC")
    List<Object[]> finAllProductByOrder(@Param("userId") int userId);


    @Query("SELECT b.id, c.fullname, e.name, f.img, d.price, a.address, b.quantity, (b.quantity * b.price) AS totalPrice, a.createDate, b.order.id " +
            "FROM Order a, Order_detail b, User c, ProductVariants d, Product e, Image f " +
            "WHERE a.id = b.order.id " +
            "AND b.productVariant.id = d.id " +
            "AND a.user.id = c.id " +
            "AND d.product.id = e.id " +
            "AND f.product.id = e.id " +
            "AND f.id = (SELECT MIN(i.id) FROM Image i WHERE i.product.id = e.id)" +
            "AND a.id = :orderId  " +
            "ORDER BY a.id DESC")
    List<Object[]> findAllOrderDetail(@Param("orderId") int orderId);


}
