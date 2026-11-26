package com.example.service;

import com.example.model.Reservation;
import com.example.model.Room;
import com.example.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Business logic for creating, listing and removing room reservations.
 * Centralises the "is this slot full?" capacity check so it is enforced
 * consistently everywhere a reservation can be created, instead of being
 * duplicated (and sometimes skipped) across controllers.
 */
public interface ReservationService {

    /**
     * Creates a reservation for the given user/room/time, rejecting the
     * request if the room has already reached capacity for that slot.
     *
     * @throws IllegalStateException if the room is already at capacity for this slot
     */
    Reservation addReservation(User user, Room room, LocalDateTime dateTime);

    /**
     * Creates a reservation with a specific creator (e.g., "ADMIN" or "SELF").
     *
     * @throws IllegalStateException if the room is already at capacity for this slot
     */
    Reservation addReservation(User user, Room room, LocalDateTime dateTime, String createdBy);

    /** Returns true if the room still has free capacity at the given time. */
    boolean hasAvailableCapacity(Long roomId, LocalDateTime dateTime, int capacity);

    /** Reservations for a room on a given date, grouped by "HH:mm" time slot. */
    Map<String, List<Map<String, String>>> getScheduleForRoomAndDate(Long roomId, LocalDate date);

    void deleteReservation(Long reservationId);

    /** Get all reservations for a specific user. */
    List<Reservation> getUserReservations(User user);

    /** Check if user already has a reservation on a specific date. */
    boolean hasReservationOnDate(User user, LocalDate date);

    /** Get reservation details for a user on a specific date (room name, time). */
    Reservation getReservationOnDate(User user, LocalDate date);
}