package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Color;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColorJpa extends JpaRepository<Color, Integer> {
}
