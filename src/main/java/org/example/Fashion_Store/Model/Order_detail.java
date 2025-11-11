package org.example.Fashion_Store.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name="order_details")
public class Order_detail {
    @Id
    // làm id tự tăng
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name="variant_id")
    @JsonIgnore

// trỏ vào cột khóa ngoại variant_id trong bảng order_details
    ProductVariants productVariant;

    @ManyToOne
    @JoinColumn(name="order_id")
    Order order;

    @Column(name="quantity", nullable = false)
    private int quantity;

    @Column(name="price",nullable = false)
    private double price;

    @Column(name="color", nullable = false, length = 255, columnDefinition = "nvarchar(255)")
    private String color;

    @Column(name="size", nullable = false, length = 255, columnDefinition = "nvarchar(255)")
    private String size;

}
