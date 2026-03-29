package com.devsenior.nflappo.reservation.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.nflappo.reservation.model.entity.Reservation;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByDateAndTime(LocalDate date, LocalTime time);
    boolean existsByDateAndTimeAndStatusNot(LocalDate date, LocalTime time, ReservationStatus status);
}
