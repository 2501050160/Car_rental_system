package com.rental.carrental.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer days;
    private Integer bookingHours;
    private Double totalPrice;
    private String status; // e.g., UPCOMING, CANCELLED, COMPLETED

    // Cancellation Policy Fields
    private static final Integer CANCELLATION_DEADLINE_HOURS = 12;
    private static final Double CANCELLATION_FEE_PERCENTAGE = 20.0; // 20% fee

    private Double refundAmount = 0.0;
    private LocalDateTime cancellationRequestedAt;
    private String cancellationReason;

    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "UPCOMING";
        }
    }

    public boolean canBeCancelled() {
        if (!"UPCOMING".equals(status) || startDate == null) {
            return false;
        }
        
        LocalDateTime cancellationDeadline = startDate.minusHours(CANCELLATION_DEADLINE_HOURS);
        return LocalDateTime.now().isBefore(cancellationDeadline);
    }

    public Double calculateRefund() {
        if (!canBeCancelled()) {
            return 0.0; // No refund if cancellation is not allowed
        }
        // Refund 80% of total price (20% cancellation fee)
        return totalPrice * (1 - CANCELLATION_FEE_PERCENTAGE / 100.0);
    }

    public Double getCancellationFee() {
        if (!canBeCancelled()) {
            return 0.0;
        }
        return totalPrice * (CANCELLATION_FEE_PERCENTAGE / 100.0);
    }

    public Long getHoursUntilBooking() {
        if (startDate == null) {
            return 0L;
        }
        return ChronoUnit.HOURS.between(LocalDateTime.now(), startDate);
    }
}
