package org.example.Fashion_Store.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "favourites")
public class Favourite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;


    @Temporal(TemporalType.DATE) // định dạng kiểu ngày tháng năm dd/MM/yyyy
    @Column(name = "create_date", nullable = false)
    private Date createDate;

    @ManyToOne @JoinColumn(name = "product_variant_id")
    ProductVariants productVariant;

    @ManyToOne @JoinColumn (name = "user_id")
    User user;
}
