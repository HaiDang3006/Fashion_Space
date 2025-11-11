package org.example.Fashion_Store.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "colors")
public class Color {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "color", nullable = false, length = 255)
    private String color;

    @Column(name = "actived", nullable = false)
    private boolean actived;

    @OneToMany(mappedBy = "color")
    @JsonIgnore
    List<ProductVariants> productVariants;
}
