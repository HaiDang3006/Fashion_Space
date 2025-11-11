package org.example.Fashion_Store.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cart_details")
public class Cart_Details {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @ManyToOne
    @JoinColumn(name = "product_variant_id")
    @JsonIgnore
    ProductVariants productVariant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn (name = "user_id") //Tên cột khóa ngoại
    User user;

    @Override
    public String toString() {
        return "Cart_Details{id=" + id + ", quantity=" + quantity + "}";
    }

}
