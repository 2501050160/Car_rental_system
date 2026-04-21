package com.rental.carrental.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    private static final double DEFAULT_HOURLY_DIVISOR = 24.0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private Double pricePerDay;
    private Double pricePerHour;
    private String image;
    private Integer seats;
    private String transmission;
    private String fuel;
    private Boolean active = true;
    
    @Column(length = 500)
    private String description;

    @PrePersist
    @PreUpdate
    private void normalizePricing() {
        if (pricePerHour == null || pricePerHour <= 0) {
            if (pricePerDay != null && pricePerDay > 0) {
                pricePerHour = pricePerDay / DEFAULT_HOURLY_DIVISOR;
            }
        }
        if (active == null) {
            active = true;
        }
    }
}
