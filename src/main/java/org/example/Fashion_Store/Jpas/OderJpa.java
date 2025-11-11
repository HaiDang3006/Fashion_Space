package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OderJpa extends JpaRepository<Order, Integer> {
    @Query(value = "SELECT SUM(od.price) AS tongDoanhThu, " +
            "MONTH(o.create_date) AS Thang, " +
            "YEAR(o.create_date) AS nam " +
            "FROM orders o, order_details od " +
            "WHERE o.id = od.order_id " +
            "AND o.create_date " +
            "BETWEEN " +
            "(SELECT TOP 1 create_date FROM orders " +
            "WHERE YEAR(create_date) = YEAR(GETDATE())) " +
            "AND " +
            "(SELECT TOP 1 create_date FROM orders " +
            "WHERE YEAR(create_date) = YEAR(GETDATE()) " +
            "ORDER BY create_date DESC) " +
            "AND o.actived = 1 " +
            "GROUP BY MONTH(o.create_date), YEAR(o.create_date);", nativeQuery = true)
    List<Object[]> lineChart(); // lấy dữ liệu trong năm hiện tại cho biểu đồ đường

    @Query(value = "SELECT SUM(od.price) AS tongDoanhThu, " +
            "MONTH(o.create_date) AS Thang, " +
            "YEAR(o.create_date) AS nam " +
            "FROM orders o, order_details od " +
            "WHERE o.id = od.order_id " +
            "AND o.create_date BETWEEN ?1 AND ?2 " +
            "AND o.actived = 1 " +
            "GROUP BY MONTH(o.create_date), YEAR(o.create_date);", nativeQuery = true)
    List<Object[]> lineChartByTime(String first, String last); // lấy dữ liệu theo người đùng nhập cho biểu đồ đường

    @Query(value = "SELECT MIN(create_date) FROM orders WHERE actived = 1", nativeQuery = true)
    String firstYear(); // tìm ngày tạo nhỏ nhất trong hóa đơn khi người dùng không nhập ngày bắt đầu

    @Query(value = "SELECT COUNT(*) FROM users WHERE role != 1 AND actived = 1", nativeQuery = true)
    String quantityClient(); // lấy tổng số lượng khách hàng

    @Query(value = "SELECT COUNT(*) FROM product_variants WHERE actived = 1", nativeQuery = true)
    String quantityProduct(); // lấy tổng số lượng sản phẩm

    @Query(value = "SELECT SUM(od.price) AS tongDoanhThuThangHienTai " +
            "FROM orders o, order_details od " +
            "WHERE o.id = od.order_id " +
            "AND MONTH(o.create_date) = MONTH(GETDATE()) " +
            "AND YEAR(o.create_date) = YEAR(GETDATE()) " +
            "AND o.actived = 1", nativeQuery = true)
    String revenueThisMonth(); // lấy danh thu tháng hiện tại

    @Query(value = "SELECT SUM(od.price) " +
            "FROM orders o, order_details od " +
            "WHERE o.id = od.order_id " +
            "AND o.actived = 1", nativeQuery = true)
    String revenueTotal(); // lấy tổng danh thu

    @Query(value = "SELECT TOP 2 p.name, od.variant_id, COUNT(od.variant_id) " +
            "FROM order_details od, product_variants pv, products p " +
            "WHERE od.variant_id = pv.id_variants " +
            "AND pv.product_id = p.id " +
            "AND pv.actived = 1 " +
            "GROUP BY p.name, od.variant_id", nativeQuery = true)
    List<Object[]> countProduct(); // tìm 2 sản phẩm có số lượt mua nhiều nhất

    @Query(value = "SELECT pv.price, s.size, c.color, p.id, p.name, pv.id_variants, i.img " +
            "FROM product_variants pv, sizes s, colors c, products p, images i " +
            "WHERE pv.color_id = c.id " +
            "AND p.id = pv.product_id " +
            "AND p.id = i.product_id " +
            "AND pv.size_id = s.id " +
            "AND i.id = (SELECT MIN(id) FROM images WHERE id = p.id) " +
            "AND pv.id_variants = ?1", nativeQuery = true)
    List<Object[]> findColorAndSizeByProductVariant(Integer idVariant); // tìm thông tin của sản phẩm có lượt mua nhiều nhất

    @Query(value = "SELECT TOP 5 p.name, COUNT(f.product_variant_id) " +
            "FROM favourites f, product_variants pv, products p " +
            "WHERE f.product_variant_id = pv.id_variants " +
            "AND p.id = pv.product_id " +
            "AND pv.actived = 1" +
            "GROUP BY p.name", nativeQuery = true)
    List<Object[]> productFavourites(); // tìm 5 sản phẩm được yêu thích nhất chô biểu đồ tròn

    @Query(value = "SELECT o.id, u.fullname, o.address, o.create_date, o.payments_status " +
            "FROM orders o, users u " +
            "WHERE o.user_id = u.id " +
            "ORDER BY o.id DESC", nativeQuery = true)
    Page<Object[]> findAllOrder(Pageable pageable); // lấy danh sách các hóa đơn

    @Query(value = "SELECT od.id, p.name, od.color, od.size, od.quantity, od.price " +
            "FROM orders o, order_details od, product_variants pv, products p " +
            "WHERE od.variant_id = pv.id_variants " +
            "AND o.id = od.order_id " +
            "AND p.id = pv.product_id " +
            "AND o.id = ?1", nativeQuery = true)
    Page<Object[]> findOrderDetailByOrderId(Integer orderId, Pageable pageable); // lấy danh sách hóa đơn chi tiết từ id của hóa đơn
}
