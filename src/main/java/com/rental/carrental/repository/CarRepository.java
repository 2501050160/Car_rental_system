package com.rental.carrental.repository;

import com.rental.carrental.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByCategoryAndActiveTrue(String category);
    List<Car> findByActiveTrue();
}
