package org.example.Fashion_Store.Model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "fullname", nullable = false, columnDefinition = "nvarchar(255)")
    private String fullname;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "image", nullable = false, columnDefinition = "nvarchar(255)")
    private String image;

    @Column(name = "actived", nullable = true)
    private boolean actived;

    @Column(name = "role", nullable = false)
    private int role;

    @OneToMany(mappedBy = "user")
    List<Order> orders;

    @OneToMany(mappedBy = "user")
    List<Address> addresses;

    @OneToMany(mappedBy = "user")
    List<Cart_Details> cart_details;

    @OneToMany(mappedBy = "user")
    List<Favourite> favourites;

    @Override
    public String toString() {
        return "User{id=" + id + ", fullname=" + fullname + ", email=" + email + "}";
    }

}
