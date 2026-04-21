package com.rental.carrental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarRentalApplication {

	public static void main(String[] args) {
		try {
			SpringApplication.run(CarRentalApplication.class, args);
			System.out.println("--------------------------------------");
			System.out.println("   LUXERENT APPLICATION STARTED    ");
			System.out.println("   URL: http://localhost:8080      ");
			System.out.println("--------------------------------------");
		} catch (Exception e) {
			System.err.println("CRITICAL: Application failed to start.");
			e.printStackTrace();
		}
	}
}
