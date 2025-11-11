package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Order_detail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderDetailJpa extends JpaRepository<Order_detail, Integer> {

    @Query("SELECT a FROM Order_detail a WHERE a.order.id = :id")
    List<Order_detail> finAllByOrder(@Param("id") int id);


}
