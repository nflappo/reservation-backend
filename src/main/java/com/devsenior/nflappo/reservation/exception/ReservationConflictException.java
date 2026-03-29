package com.devsenior.nflappo.reservation.exception;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationConflictException extends RuntimeException {

    public ReservationConflictException(LocalDate date, LocalTime time) {
        super("A reservation already exists for " + date + " at " + time);
    }
}
