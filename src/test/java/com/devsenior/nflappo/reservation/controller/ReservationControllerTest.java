package com.devsenior.nflappo.reservation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.devsenior.nflappo.reservation.dto.ReservationRequest;
import com.devsenior.nflappo.reservation.dto.ReservationResponse;
import com.devsenior.nflappo.reservation.exception.ReservationConflictException;
import com.devsenior.nflappo.reservation.exception.ResourceNotFoundException;
import com.devsenior.nflappo.reservation.model.entity.Reservation.ReservationStatus;
import com.devsenior.nflappo.reservation.service.ReservationService;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    private ReservationResponse buildResponse(Long id, ReservationStatus status) {
        ReservationResponse response = new ReservationResponse();
        response.setId(id);
        response.setCustomerName("John Doe");
        response.setDate(LocalDate.of(2026, 3, 21));
        response.setTime(LocalTime.of(10, 0));
        response.setService("Haircut");
        response.setStatus(status);
        return response;
    }

    @Test
    void findAll_returnsPageOfReservations() throws Exception {
        List<ReservationResponse> reservations = List.of(
                buildResponse(1L, ReservationStatus.ACTIVE),
                buildResponse(2L, ReservationStatus.ACTIVE));
        PageRequest pageable = PageRequest.of(0, 20);
        when(reservationService.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(reservations, pageable, reservations.size()));

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].customerName").value("John Doe"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void findById_existingId_returnsReservation() throws Exception {
        when(reservationService.findById(1L)).thenReturn(buildResponse(1L, ReservationStatus.ACTIVE));

        mockMvc.perform(get("/api/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void findById_missingId_returns404() throws Exception {
        when(reservationService.findById(99L)).thenThrow(new ResourceNotFoundException("Reservation", 99L));

        mockMvc.perform(get("/api/reservations/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_noConflict_returns201() throws Exception {
        when(reservationService.save(any(ReservationRequest.class))).thenReturn(buildResponse(1L, ReservationStatus.ACTIVE));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerName": "John Doe",
                                    "date": "2027-01-15",
                                    "time": "10:00:00",
                                    "service": "Haircut"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void create_conflictingSlot_returns409() throws Exception {
        when(reservationService.save(any(ReservationRequest.class)))
                .thenThrow(new ReservationConflictException(LocalDate.of(2026, 3, 21), LocalTime.of(10, 0)));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerName": "John Doe",
                                    "date": "2027-01-15",
                                    "time": "10:00:00",
                                    "service": "Haircut"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void update_existingId_returnsUpdatedReservation() throws Exception {
        ReservationResponse updated = buildResponse(1L, ReservationStatus.ACTIVE);
        updated.setCustomerName("Jane Doe");
        when(reservationService.update(eq(1L), any(ReservationRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/reservations/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerName": "Jane Doe",
                                    "date": "2027-01-15",
                                    "time": "10:00:00",
                                    "service": "Haircut"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Jane Doe"));
    }

    @Test
    void cancel_existingId_returnsCancelledReservation() throws Exception {
        when(reservationService.cancel(1L)).thenReturn(buildResponse(1L, ReservationStatus.CANCELLED));

        mockMvc.perform(patch("/api/reservations/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void create_blankCustomerName_returns400() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerName": "",
                                    "date": "2027-01-15",
                                    "time": "10:00:00",
                                    "service": "Haircut"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.customerName").exists());
    }

    @Test
    void create_nullDate_returns400() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerName": "John Doe",
                                    "time": "10:00:00",
                                    "service": "Haircut"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.date").exists());
    }

    @Test
    void delete_existingId_returns204() throws Exception {
        mockMvc.perform(delete("/api/reservations/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_missingId_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Reservation", 99L))
                .when(reservationService).deleteById(99L);

        mockMvc.perform(delete("/api/reservations/99"))
                .andExpect(status().isNotFound());
    }
}
