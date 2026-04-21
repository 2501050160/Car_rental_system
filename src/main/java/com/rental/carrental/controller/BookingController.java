package com.rental.carrental.controller;

import com.rental.carrental.model.Booking;
import com.rental.carrental.model.Car;
import com.rental.carrental.model.User;
import com.rental.carrental.repository.BookingRepository;
import com.rental.carrental.repository.CarRepository;
import com.rental.carrental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private static final int MINIMUM_BOOKING_HOURS = 12;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<Booking> getAllBookings(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login to view bookings");
        }

        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping
    public Booking createBooking(@RequestBody Booking bookingRequest, HttpSession session) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login to make a booking");
        }

        // Get user from session
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found. Please login again."));

        if (bookingRequest.getCar() == null || bookingRequest.getCar().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Car is required");
        }
        if (bookingRequest.getStartDate() == null || bookingRequest.getEndDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking start and end time are required");
        }
        if (!bookingRequest.getStartDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time must be in the future");
        }
        if (!bookingRequest.getEndDate().isAfter(bookingRequest.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }

        Car car = carRepository.findById(bookingRequest.getCar().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
        if (!Boolean.TRUE.equals(car.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This car is not available for booking");
        }

        long bookingHours = ChronoUnit.HOURS.between(bookingRequest.getStartDate(), bookingRequest.getEndDate());
        if (bookingHours < MINIMUM_BOOKING_HOURS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum booking duration is 12 hours");
        }
        int days = (int) Math.ceil(bookingHours / 24.0);
        bookingRequest.setCar(car);
        bookingRequest.setUser(user);
        bookingRequest.setDays(days);
        bookingRequest.setBookingHours((int) bookingHours);
        bookingRequest.setTotalPrice(bookingHours * car.getPricePerHour());
        bookingRequest.setStatus("UPCOMING");
        return bookingRepository.save(bookingRequest);
    }

    @PutMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable Long id, HttpSession session) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login to cancel a booking");
        }

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        // Check if booking belongs to the current user
        if (!booking.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only cancel your own bookings");
        }

        // Check if cancellation is allowed
        if (!booking.canBeCancelled()) {
            long hoursUntilBooking = booking.getHoursUntilBooking();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Cancellation is only allowed 12 hours before booking. Hours remaining: " + hoursUntilBooking);
        }

        double refundAmount = booking.calculateRefund();
        booking.setStatus("CANCELLED");
        booking.setCancellationRequestedAt(LocalDateTime.now());
        booking.setRefundAmount(refundAmount);

        return bookingRepository.save(booking);
    }

    @GetMapping("/{id}/cancellation-info")
    public CancellationInfo getCancellationInfo(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        return new CancellationInfo(
            booking.canBeCancelled(),
            booking.getHoursUntilBooking(),
            booking.calculateRefund(),
            booking.getCancellationFee(),
            booking.getTotalPrice()
        );
    }

    // Inner class for cancellation information
    public static class CancellationInfo {
        public boolean canCancel;
        public long hoursUntilBooking;
        public double refundAmount;
        public double cancellationFee;
        public double totalAmount;

        public CancellationInfo(boolean canCancel, long hoursUntilBooking, double refundAmount, 
                               double cancellationFee, double totalAmount) {
            this.canCancel = canCancel;
            this.hoursUntilBooking = hoursUntilBooking;
            this.refundAmount = refundAmount;
            this.cancellationFee = cancellationFee;
            this.totalAmount = totalAmount;
        }
    }
}
