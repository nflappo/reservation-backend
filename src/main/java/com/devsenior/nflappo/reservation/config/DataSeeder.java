package com.devsenior.nflappo.reservation.config;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.devsenior.nflappo.reservation.model.entity.Product;
import com.devsenior.nflappo.reservation.model.entity.Reservation;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;
import com.devsenior.nflappo.reservation.repository.ProductRepository;
import com.devsenior.nflappo.reservation.repository.ReservationRepository;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final ProductRepository productRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public void run(ApplicationArguments args) {
        seedProducts();
        seedReservations();
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        productRepository.saveAll(List.of(
                new Product(null, "Haircut", 25.0),
                new Product(null, "Beard Trim", 15.0),
                new Product(null, "Hair & Beard", 35.0),
                new Product(null, "Hair Coloring", 60.0),
                new Product(null, "Deep Conditioning", 40.0)
        ));

        log.info("[DataSeeder] Products seeded.");
    }

    private void seedReservations() {
        if (reservationRepository.count() > 0) return;

        reservationRepository.saveAll(List.of(
                new Reservation(null, "John Doe", LocalDate.now().plusDays(1), LocalTime.of(9, 0), "Haircut", ReservationStatus.ACTIVE),
                new Reservation(null, "Jane Smith", LocalDate.now().plusDays(1), LocalTime.of(10, 0), "Hair Coloring", ReservationStatus.ACTIVE),
                new Reservation(null, "Bob Johnson", LocalDate.now().plusDays(2), LocalTime.of(11, 0), "Beard Trim", ReservationStatus.ACTIVE),
                new Reservation(null, "Alice Brown", LocalDate.now().plusDays(2), LocalTime.of(14, 0), "Hair & Beard", ReservationStatus.CANCELLED),
                new Reservation(null, "Carlos Lopez", LocalDate.now().plusDays(3), LocalTime.of(16, 0), "Deep Conditioning", ReservationStatus.ACTIVE)
        ));

        log.info("[DataSeeder] Reservations seeded.");
    }
}
