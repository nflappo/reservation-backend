package com.devsenior.nflappo.reservation.dto;

import com.devsenior.nflappo.reservation.model.entity.Reservation;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationResponse {
    private Long id;
    private String customerName;
    private LocalDate date;
    private LocalTime time;
    private String service;
    private ReservationStatus status;

    public static ReservationResponse from(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.id = reservation.getId();
        response.customerName = reservation.getCustomerName();
        response.date = reservation.getDate();
        response.time = reservation.getTime();
        response.service = reservation.getService();
        response.status = reservation.getStatus();
        return response;
    }
}
