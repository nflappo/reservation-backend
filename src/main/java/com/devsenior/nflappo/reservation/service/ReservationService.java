package com.devsenior.nflappo.reservation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsenior.nflappo.reservation.dto.ReservationRequest;
import com.devsenior.nflappo.reservation.dto.ReservationResponse;
import com.devsenior.nflappo.reservation.exception.ReservationConflictException;
import com.devsenior.nflappo.reservation.exception.ResourceNotFoundException;
import com.devsenior.nflappo.reservation.model.entity.Reservation;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;
import com.devsenior.nflappo.reservation.repository.ReservationRepository;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public Page<ReservationResponse> findAll(Pageable pageable) {
        return reservationRepository.findAll(pageable).map(ReservationResponse::from);
    }

    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return ReservationResponse.from(reservation);
    }

    @Transactional
    public ReservationResponse save(ReservationRequest request) {
        if (reservationRepository.existsByDateAndTimeAndStatusNot(request.getDate(), request.getTime(), ReservationStatus.CANCELLED)) {
            throw new ReservationConflictException(request.getDate(), request.getTime());
        }
        Reservation reservation = new Reservation(null, request.getCustomerName(), request.getDate(), request.getTime(), request.getService(), ReservationStatus.ACTIVE);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        boolean dateOrTimeChanged = !existing.getDate().equals(request.getDate())
                || !existing.getTime().equals(request.getTime());

        if (dateOrTimeChanged && reservationRepository.existsByDateAndTimeAndStatusNot(request.getDate(), request.getTime(), ReservationStatus.CANCELLED)) {
            throw new ReservationConflictException(request.getDate(), request.getTime());
        }

        existing.setCustomerName(request.getCustomerName());
        existing.setDate(request.getDate());
        existing.setTime(request.getTime());
        existing.setService(request.getService());
        return ReservationResponse.from(reservationRepository.save(existing));
    }

    @Transactional
    public ReservationResponse cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        reservation.setStatus(ReservationStatus.CANCELLED);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public void deleteById(Long id) {
        reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        reservationRepository.deleteById(id);
    }
}
