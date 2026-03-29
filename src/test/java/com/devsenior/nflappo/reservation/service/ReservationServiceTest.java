package com.devsenior.nflappo.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.devsenior.nflappo.reservation.dto.ReservationRequest;
import com.devsenior.nflappo.reservation.dto.ReservationResponse;
import com.devsenior.nflappo.reservation.exception.ReservationConflictException;
import com.devsenior.nflappo.reservation.exception.ResourceNotFoundException;
import com.devsenior.nflappo.reservation.model.entity.Reservation;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;
import com.devsenior.nflappo.reservation.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Reservation buildEntity(Long id, LocalDate date, LocalTime time, ReservationStatus status) {
        return new Reservation(id, "John Doe", date, time, "Haircut", status);
    }

    private ReservationRequest buildRequest(LocalDate date, LocalTime time) {
        ReservationRequest request = new ReservationRequest();
        request.setCustomerName("John Doe");
        request.setDate(date);
        request.setTime(time);
        request.setService("Haircut");
        return request;
    }

    @Test
    void findAll_returnsAllReservations() {
        List<Reservation> reservations = List.of(
                buildEntity(1L, LocalDate.of(2026, 3, 21), LocalTime.of(10, 0), ReservationStatus.ACTIVE),
                buildEntity(2L, LocalDate.of(2026, 3, 22), LocalTime.of(11, 0), ReservationStatus.ACTIVE));
        PageRequest pageable = PageRequest.of(0, 20);
        when(reservationRepository.findAll(pageable)).thenReturn(new PageImpl<>(reservations, pageable, reservations.size()));

        assertThat(reservationService.findAll(pageable).getContent()).hasSize(2);
    }

    @Test
    void findById_existingId_returnsReservation() {
        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(buildEntity(1L, LocalDate.of(2026, 3, 21), LocalTime.of(10, 0), ReservationStatus.ACTIVE)));

        ReservationResponse result = reservationService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void findById_missingId_throwsResourceNotFoundException() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void save_noConflict_setsActiveAndSaves() {
        LocalDate date = LocalDate.of(2026, 3, 21);
        LocalTime time = LocalTime.of(10, 0);
        Reservation saved = buildEntity(1L, date, time, ReservationStatus.ACTIVE);

        when(reservationRepository.existsByDateAndTimeAndStatusNot(date, time, ReservationStatus.CANCELLED)).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(saved);

        ReservationResponse result = reservationService.save(buildRequest(date, time));

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void save_conflictingSlot_throwsReservationConflictException() {
        LocalDate date = LocalDate.of(2026, 3, 21);
        LocalTime time = LocalTime.of(10, 0);

        when(reservationRepository.existsByDateAndTimeAndStatusNot(date, time, ReservationStatus.CANCELLED)).thenReturn(true);

        assertThatThrownBy(() -> reservationService.save(buildRequest(date, time)))
                .isInstanceOf(ReservationConflictException.class);
    }

    @Test
    void update_noConflict_updatesFields() {
        LocalDate oldDate = LocalDate.of(2026, 3, 21);
        LocalDate newDate = LocalDate.of(2026, 3, 22);
        LocalTime time = LocalTime.of(10, 0);

        Reservation existing = buildEntity(1L, oldDate, time, ReservationStatus.ACTIVE);
        ReservationRequest request = new ReservationRequest();
        request.setCustomerName("Jane Doe");
        request.setDate(newDate);
        request.setTime(time);
        request.setService("Massage");

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(reservationRepository.existsByDateAndTimeAndStatusNot(newDate, time, ReservationStatus.CANCELLED)).thenReturn(false);
        when(reservationRepository.save(existing)).thenReturn(existing);

        ReservationResponse result = reservationService.update(1L, request);

        assertThat(result.getCustomerName()).isEqualTo("Jane Doe");
        assertThat(result.getDate()).isEqualTo(newDate);
    }

    @Test
    void update_conflictingSlot_throwsReservationConflictException() {
        LocalDate oldDate = LocalDate.of(2026, 3, 21);
        LocalDate newDate = LocalDate.of(2026, 3, 22);
        LocalTime time = LocalTime.of(10, 0);

        Reservation existing = buildEntity(1L, oldDate, time, ReservationStatus.ACTIVE);
        ReservationRequest request = buildRequest(newDate, time);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(reservationRepository.existsByDateAndTimeAndStatusNot(newDate, time, ReservationStatus.CANCELLED)).thenReturn(true);

        assertThatThrownBy(() -> reservationService.update(1L, request))
                .isInstanceOf(ReservationConflictException.class);
    }

    @Test
    void cancel_setsStatusCancelled() {
        Reservation reservation = buildEntity(1L, LocalDate.of(2026, 3, 21), LocalTime.of(10, 0), ReservationStatus.ACTIVE);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        ReservationResponse result = reservationService.cancel(1L);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void deleteById_existingId_callsRepository() {
        Reservation reservation = buildEntity(1L, LocalDate.of(2026, 3, 21), LocalTime.of(10, 0), ReservationStatus.ACTIVE);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationService.deleteById(1L);

        verify(reservationRepository).deleteById(1L);
    }

    @Test
    void deleteById_missingId_throwsResourceNotFoundException() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
