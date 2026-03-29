package com.devsenior.nflappo.reservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.devsenior.nflappo.reservation.model.entity.Reservation;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;

@DataJpaTest
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository reservationRepository;

    private Reservation buildReservation(LocalDate date, LocalTime time) {
        return new Reservation(null, "John Doe", date, time, "Haircut", ReservationStatus.ACTIVE);
    }

    @Test
    void save_persistsReservation() {
        Reservation reservation = buildReservation(LocalDate.of(2026, 3, 21), LocalTime.of(10, 0));

        Reservation saved = reservationRepository.save(reservation);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCustomerName()).isEqualTo("John Doe");
        assertThat(saved.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void existsByDateAndTime_existingSlot_returnsTrue() {
        LocalDate date = LocalDate.of(2026, 3, 21);
        LocalTime time = LocalTime.of(10, 0);
        reservationRepository.save(buildReservation(date, time));

        boolean exists = reservationRepository.existsByDateAndTime(date, time);

        assertThat(exists).isTrue();
    }

    @Test
    void existsByDateAndTime_differentSlot_returnsFalse() {
        LocalDate date = LocalDate.of(2026, 3, 21);
        reservationRepository.save(buildReservation(date, LocalTime.of(10, 0)));

        boolean exists = reservationRepository.existsByDateAndTime(date, LocalTime.of(11, 0));

        assertThat(exists).isFalse();
    }

    @Test
    void existsByDateAndTime_differentDate_returnsFalse() {
        LocalTime time = LocalTime.of(10, 0);
        reservationRepository.save(buildReservation(LocalDate.of(2026, 3, 21), time));

        boolean exists = reservationRepository.existsByDateAndTime(LocalDate.of(2026, 3, 22), time);

        assertThat(exists).isFalse();
    }

    @Test
    void existsByDateAndTimeAndStatusNot_cancelledSlot_returnsFalse() {
        LocalDate date = LocalDate.of(2026, 3, 21);
        LocalTime time = LocalTime.of(10, 0);
        Reservation cancelled = new Reservation(null, "John Doe", date, time, "Haircut", ReservationStatus.CANCELLED);
        reservationRepository.save(cancelled);

        boolean exists = reservationRepository.existsByDateAndTimeAndStatusNot(date, time, ReservationStatus.CANCELLED);

        assertThat(exists).isFalse();
    }

    @Test
    void existsByDateAndTimeAndStatusNot_activeSlot_returnsTrue() {
        LocalDate date = LocalDate.of(2026, 3, 21);
        LocalTime time = LocalTime.of(10, 0);
        reservationRepository.save(buildReservation(date, time));

        boolean exists = reservationRepository.existsByDateAndTimeAndStatusNot(date, time, ReservationStatus.CANCELLED);

        assertThat(exists).isTrue();
    }

    @Test
    void deleteById_removesReservation() {
        Reservation saved = reservationRepository.save(
                buildReservation(LocalDate.of(2026, 3, 21), LocalTime.of(10, 0)));

        reservationRepository.deleteById(saved.getId());

        assertThat(reservationRepository.findById(saved.getId())).isEmpty();
    }
}
