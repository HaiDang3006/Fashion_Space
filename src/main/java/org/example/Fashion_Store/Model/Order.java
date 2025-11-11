package org.example.Fashion_Store.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name="orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id", nullable = false)
    private int id;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Temporal(TemporalType.DATE) // định dạng kiểu ngày tháng năm dd/MM/yyyy
    @Column(name = "create_date",nullable = false)
    private Date createDate;

    @Column(name = "actived",nullable = false)
    private boolean actived;

    @Column(name = "payments_status")
    private String payments_status;

    @ManyToOne
    @JoinColumn(name = "user_id")
    User user;

    @OneToMany(mappedBy = "order")
    List<Order_detail> orderDetails;

    @OneToMany(mappedBy = "order")
    List<payments> payments;

}
