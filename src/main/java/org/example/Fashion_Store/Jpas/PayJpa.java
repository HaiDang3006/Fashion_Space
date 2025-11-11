package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.payments;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayJpa extends JpaRepository<payments, Integer> {
}
