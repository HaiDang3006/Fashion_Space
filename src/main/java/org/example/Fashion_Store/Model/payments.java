package org.example.Fashion_Store.Model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name="payments")
public class payments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "transaction_code", nullable = false, length = 255)
    private String transaction_code;

    @Column(name = "price", nullable = false, length = 255)
    private float price;

    @Temporal(TemporalType.DATE) // định dạng kiểu ngày tháng năm dd/MM/yyyy
    @Column(name = "pay_date",nullable = false)
    private Date pay_date;

    @Column(name = "bank_code", nullable = false, length = 255)
    private String bank_code;

    @Column(name = "reponse_code", nullable = false, length = 255)
    private String reponse_code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    Order order;

}
