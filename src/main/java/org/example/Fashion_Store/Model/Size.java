package org.example.Fashion_Store.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sizes")
public class Size {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "size", nullable = false, length = 255)
    private String size;

    @Column(name = "actived", nullable = false)
    private boolean actived;


    @OneToMany(mappedBy = "size")
    @JsonIgnore
    List<ProductVariants> productVariants;
}
