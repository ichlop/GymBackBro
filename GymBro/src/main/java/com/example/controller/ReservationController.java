package com.example.controller;

import com.example.DTO.UserDTO;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Reservation;
import com.example.model.Room;
import com.example.model.User;
import com.example.repository.RoomRepository;
import com.example.service.ReservationService;
import com.example.service.RoomService;
import com.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * REST API for managing room reservations from the admin UI. All endpoints
 * require ADMIN authority (see SecurityConfig). Business logic (capacity
 * checks, schedule grouping) lives in {@link ReservationService}.
 */
@RestController
@RequestMapping("/reservation")
public class ReservationController {

    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ReservationService reservationService;
    private final UserService userService;
    private final RoomRepository roomRepository;
    private final RoomService roomService;

    public ReservationController(ReservationService reservationService, UserService userService,
                                  RoomRepository roomRepository, RoomService roomService) {
        this.reservationService = reservationService;
        this.userService = userService;
        this.roomRepository = roomRepository;
        this.roomService = roomService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addReservation(@RequestParam String fullName,
                                                  @RequestParam String roomName,
                                                  @RequestParam String dateTime) {
        log.info("Adding reservation: fullName={}, roomName={}, dateTime={}", fullName, roomName, dateTime);
        
        User user = userService.findUserByFullName(fullName);
        Room room = roomService.findByName(roomName);
        
        if (user == null) {
            log.warn("User not found with fullName: {}", fullName);
            return ResponseEntity.badRequest().body("User not found");
        }
        
        if (room == null) {
            log.warn("Room not found with name: {}", roomName);
            return ResponseEntity.badRequest().body("Room not found");
        }

        LocalDateTime reservationDateTime;
        try {
            reservationDateTime = LocalDateTime.parse(dateTime, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Invalid date format. Expected format: yyyy-MM-dd HH:mm");
        }

        try {
            reservationService.addReservation(user, room, reservationDateTime, "ADMIN");
            return ResponseEntity.ok("Reservation added successfully");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/getByRoom")
    public ResponseEntity<Map<String, List<Map<String, String>>>> getReservations(
            @RequestParam String room, @RequestParam String date) {
        Room foundRoom = roomRepository.findByName(room);
        if (foundRoom == null) {
            throw new ResourceNotFoundException("Room not found: " + room);
        }

        LocalDate parsedDate = LocalDate.parse(date, DATE_FORMATTER);
        return ResponseEntity.ok(reservationService.getScheduleForRoomAndDate(foundRoom.getId(), parsedDate));
    }

    @GetMapping("/athlete/details")
    public ResponseEntity<UserDTO> getAthleteDetails(@RequestParam String fullName) {
        User user = userService.findUserByFullName(fullName);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserDTO.fromUser(user));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deleteReservation(@RequestParam Long reservationId) {
        reservationService.deleteReservation(reservationId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Reservation deleted successfully"));
    }
}