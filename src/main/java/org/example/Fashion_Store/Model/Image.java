package org.example.Fashion_Store.Model;

import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "images")
public class Image {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "img", nullable = false, length = 255)
    private String img;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
