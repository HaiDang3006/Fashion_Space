package org.example.Fashion_Store.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "product_variants")
public class ProductVariants {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_variants")
    private int id;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "price", nullable = false)
    private int price;

    @Column(name = "actived", nullable = false)
    private boolean actived;

    @ManyToOne
    @JoinColumn(name = "color_id")
    Color color;

    @ManyToOne
    @JoinColumn(name = "size_id")
    Size size;

    @ManyToOne
    @JoinColumn(name = "product_id")
    @JsonIgnore
    Product product;

    @OneToMany(mappedBy = "productVariant")
    List<Order_detail> orderDetails;

    @OneToMany(mappedBy = "productVariant")
    @JsonIgnore
    List<Cart_Details> cartDetails;

    @OneToMany(mappedBy = "productVariant")
    List<Favourite> favourites;

}
