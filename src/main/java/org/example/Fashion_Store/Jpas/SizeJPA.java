package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Size;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SizeJPA extends JpaRepository<Size, Integer> {
}
