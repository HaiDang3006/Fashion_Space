package org.example.Fashion_Store.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, columnDefinition = "nvarchar(255)")
    private String name;

    @Column(name = "image")
    private String image;

    @Column(name = "actived", nullable = false)
    private boolean actived;

    @OneToMany(mappedBy = "category")
    List<Product> products;
}
