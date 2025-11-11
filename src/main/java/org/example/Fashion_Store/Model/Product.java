package org.example.Fashion_Store.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, columnDefinition = "nvarchar(255)")
    private String name;

    @Column(name = "description",  columnDefinition = "nvarchar(255)")
    private String description;

    @Column(name = "actived", nullable = false)
    private boolean actived;

    @ManyToOne(fetch = FetchType.LAZY)
//    @JsonIgnore
    @JoinColumn(name = "category_id") //Tên cột khóa ngoại
    Category category;

    @OneToMany(mappedBy = "product")
    List<ProductVariants> productVariants;

    @OneToMany(mappedBy = "product")
    List<Image> images;

}

