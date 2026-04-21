package com.rental.carrental.controller;

import com.rental.carrental.model.Car;
import com.rental.carrental.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    @Autowired
    private CarRepository carRepository;

    @GetMapping
    public List<Car> getAllCars(@RequestParam(required = false) String category,
                                @RequestParam(defaultValue = "false") boolean includeInactive,
                                HttpSession session) {
        boolean isAdmin = "ADMIN".equals(session.getAttribute("userRole"));

        if (includeInactive && isAdmin) {
            if (category != null && !category.equalsIgnoreCase("All")) {
                return carRepository.findAll().stream()
                        .filter(car -> category.equalsIgnoreCase(car.getCategory()))
                        .toList();
            }
            return carRepository.findAll();
        }

        if (category != null && !category.equalsIgnoreCase("All")) {
            return carRepository.findByCategoryAndActiveTrue(category);
        }
        return carRepository.findByActiveTrue();
    }

    @GetMapping("/{id}")
    public Car getCarById(@PathVariable Long id) {
        return carRepository.findById(id).orElseThrow(() -> new RuntimeException("Car not found"));
    }

    @PostMapping
    public Car createCar(@RequestBody Car car, HttpSession session) {
        requireAdmin(session);
        car.setId(null);
        car.setActive(true);
        validateCar(car);
        return carRepository.save(car);
    }

    @PutMapping("/{id}")
    public Car updateCar(@PathVariable Long id, @RequestBody Car carRequest, HttpSession session) {
        requireAdmin(session);
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));

        car.setName(carRequest.getName());
        car.setCategory(carRequest.getCategory());
        car.setPricePerDay(carRequest.getPricePerDay());
        car.setPricePerHour(carRequest.getPricePerHour());
        car.setImage(carRequest.getImage());
        car.setSeats(carRequest.getSeats());
        car.setTransmission(carRequest.getTransmission());
        car.setFuel(carRequest.getFuel());
        car.setDescription(carRequest.getDescription());
        if (carRequest.getActive() != null) {
            car.setActive(carRequest.getActive());
        }
        validateCar(car);
        return carRepository.save(car);
    }

    @DeleteMapping("/{id}")
    public Car deleteCar(@PathVariable Long id, HttpSession session) {
        requireAdmin(session);
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
        car.setActive(false);
        return carRepository.save(car);
    }

    private void requireAdmin(HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    private void validateCar(Car car) {
        if (car.getName() == null || car.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Car name is required");
        }
        if (car.getCategory() == null || car.getCategory().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is required");
        }
        if (car.getPricePerDay() == null || car.getPricePerDay() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Daily price must be greater than zero");
        }
        if (car.getPricePerHour() == null || car.getPricePerHour() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hourly price must be greater than zero");
        }
        if (car.getSeats() == null || car.getSeats() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seats must be greater than zero");
        }
    }
}
