package com.rental.carrental.config;

import com.rental.carrental.model.Car;
import com.rental.carrental.model.User;
import com.rental.carrental.repository.CarRepository;
import com.rental.carrental.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DataInitializer {

    private static final Map<String, Car> DEFAULT_CARS = new LinkedHashMap<>();

    static {
        DEFAULT_CARS.put("Tesla Model S Plaid", new Car(null, "Tesla Model S Plaid", "Luxury", 1500.0, 62.5, "/images/tesla.png", 5, "Automatic", "Electric", true, "Executive electric performance with long-range comfort for premium city and highway drives."));
        DEFAULT_CARS.put("Porsche 911 Carrera", new Car(null, "Porsche 911 Carrera", "Sports", 3000.0, 125.0, "/images/porsche.png", 2, "Automatic", "Petrol", true, "A precision sports coupe for clients who want sharp handling and unmistakable style."));
        DEFAULT_CARS.put("Range Rover SV", new Car(null, "Range Rover SV", "SUV", 3500.0, 145.83, "/images/range_rover.png", 5, "Automatic", "Hybrid", true, "Flagship SUV luxury with commanding road presence and refined all-day comfort."));
        DEFAULT_CARS.put("Mercedes-Benz S-Class", new Car(null, "Mercedes-Benz S-Class", "Luxury", 2200.0, 91.67, "/images/mercedes.png", 5, "Automatic", "Petrol", true, "Rear-seat indulgence, advanced cabin tech, and a composed chauffeur-class experience."));
        DEFAULT_CARS.put("Lamborghini Urus", new Car(null, "Lamborghini Urus", "SUV", 6500.0, 270.83, "/images/lamborghini.png", 5, "Automatic", "Petrol", true, "An exotic SUV that blends dramatic design with thrilling performance for special occasions."));
        DEFAULT_CARS.put("Audi RS e-tron GT", new Car(null, "Audi RS e-tron GT", "Sports", 5000.0, 208.33, "/images/audi.png", 4, "Automatic", "Electric", true, "A futuristic grand tourer with bold electric power and a sleek luxury cabin."));
    }

    @Bean
    CommandLineRunner initDatabase(CarRepository carRepository, UserRepository userRepository) {
        return args -> {
            // Initialize default admin account
            if (userRepository.findByEmail("admin@luxerent.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@luxerent.com");
                admin.setPassword("Admin@123");
                admin.setFirstName("Luxe");
                admin.setLastName("Admin");
                admin.setPhone("+91-9999999999");
                admin.setCity("Delhi");
                admin.setRole("ADMIN");
                admin.setIsActive(true);
                userRepository.save(admin);
                System.out.println("✅ Default admin account created!");
                System.out.println("   Email: admin@luxerent.com");
                System.out.println("   Password: Admin@123");
            }

            // Initialize cars
            if (carRepository.count() == 0) {
                carRepository.saveAll(DEFAULT_CARS.values());
                return;
            }

            List<Car> existingCars = carRepository.findAll();
            boolean changed = false;

            for (Car car : existingCars) {
                Car defaults = DEFAULT_CARS.get(car.getName());
                if (defaults == null) {
                    continue;
                }

                if (car.getImage() == null || car.getImage().isBlank() || !car.getImage().startsWith("/images/")) {
                    car.setImage(defaults.getImage());
                    changed = true;
                }
                if (car.getPricePerDay() == null || car.getPricePerDay() <= 0) {
                    car.setPricePerDay(defaults.getPricePerDay());
                    changed = true;
                }
                if (car.getPricePerHour() == null || car.getPricePerHour() <= 0) {
                    car.setPricePerHour(defaults.getPricePerHour());
                    changed = true;
                }
                if (car.getTransmission() == null || car.getTransmission().isBlank()) {
                    car.setTransmission(defaults.getTransmission());
                    changed = true;
                }
                if (car.getDescription() == null || car.getDescription().isBlank()) {
                    car.setDescription(defaults.getDescription());
                    changed = true;
                }
                if (car.getActive() == null) {
                    car.setActive(true);
                    changed = true;
                }
            }

            if (changed) {
                carRepository.saveAll(existingCars);
            }
        };
    }
}
