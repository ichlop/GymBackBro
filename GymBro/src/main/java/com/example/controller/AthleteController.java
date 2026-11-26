package com.example.controller;

import com.example.DTO.UserDTO;
import com.example.model.Room;
import com.example.model.User;
import com.example.repository.RoomRepository;
import com.example.service.ReservationService;
import com.example.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/athlete")
public class AthleteController {

    // Bookable time slots, 06:00 through 21:00 inclusive.
    private static final List<LocalTime> TIME_SLOTS = List.of(
            LocalTime.of(6, 0), LocalTime.of(7, 0), LocalTime.of(8, 0), LocalTime.of(9, 0),
            LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0), LocalTime.of(13, 0),
            LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0),
            LocalTime.of(18, 0), LocalTime.of(19, 0), LocalTime.of(20, 0), LocalTime.of(21, 0)
    );

    private final RoomRepository roomRepository;
    private final ReservationService reservationService;
    private final UserService userService;

    public AthleteController(RoomRepository roomRepository,
                              ReservationService reservationService,
                              UserService userService) {
        this.roomRepository = roomRepository;
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String athleteDashboard(Model model,
                                   @RequestParam(required = false) String success,
                                   @RequestParam(required = false) String error) {
        model.addAttribute("rooms", roomRepository.findAll());
        model.addAttribute("success", success != null);
        model.addAttribute("error", error);
        return "athlete/dashboard";
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserDTO>> searchAthletes(@RequestParam(required = false) String query) {
        List<UserDTO> results = userService.searchByFullName(query).stream()
                .map(UserDTO::fromUser)
                .toList();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/api/slots")
    public ResponseEntity<Map<String, Object>> getAvailableSlots(@RequestParam Long roomId, @RequestParam String date) {
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
            return ResponseEntity.badRequest().build();
        }

        LocalDate selectedDate;
        try {
            selectedDate = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        }

        Map<String, Boolean> slots = new LinkedHashMap<>();
        for (LocalTime timeSlot : TIME_SLOTS) {
            LocalDateTime dateTime = LocalDateTime.of(selectedDate, timeSlot);
            boolean available = reservationService.hasAvailableCapacity(roomId, dateTime, room.getCapacity());
            slots.put(timeSlot.toString(), available);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("capacity", room.getCapacity());
        result.put("slots", slots);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/reserve")
    public String reserveRoom(@RequestParam Long roomId, @RequestParam String dateTime,
                               @AuthenticationPrincipal UserDetails principal) {
        User athlete = userService.findByUsername(principal.getUsername()).orElse(null);
        Room room = roomRepository.findById(roomId).orElse(null);
        if (athlete == null || room == null) {
            return "redirect:/athlete/dashboard?error=invalid-room";
        }

        LocalDateTime parsedDateTime;
        try {
            parsedDateTime = LocalDateTime.parse(dateTime);
        } catch (DateTimeParseException exception) {
            return "redirect:/athlete/dashboard?error=invalid-date";
        }

        try {
            reservationService.addReservation(athlete, room, parsedDateTime);
            return "redirect:/athlete/dashboard?success";
        } catch (IllegalStateException e) {
            String errorMessage = e.getMessage();
            if (errorMessage.contains("already have a reservation")) {
                // Encode the error message for URL
                String encodedError = "duplicate-reservation:" + URLEncoder.encode(errorMessage, StandardCharsets.UTF_8);
                return "redirect:/athlete/dashboard?error=" + encodedError;
            } else if (errorMessage.contains("capacity")) {
                return "redirect:/athlete/dashboard?error=room-full";
            } else {
                return "redirect:/athlete/dashboard?error=" + URLEncoder.encode(errorMessage, StandardCharsets.UTF_8);
            }
        }
    }

    @GetMapping("/api/reservations")
    public ResponseEntity<List<Map<String, String>>> getMyReservations(
            @AuthenticationPrincipal UserDetails principal) {
        User athlete = userService.findByUsername(principal.getUsername()).orElse(null);
        if (athlete == null) {
            return ResponseEntity.notFound().build();
        }

        List<com.example.model.Reservation> reservations = reservationService.getUserReservations(athlete);
        List<Map<String, String>> result = reservations.stream().map(res -> {
            Map<String, String> map = new LinkedHashMap<>();
            map.put("id", String.valueOf(res.getId()));
            map.put("room", res.getRoom().getName());
            map.put("date", res.getDateTime().toLocalDate().toString());
            map.put("time", String.format("%02d:%02d", res.getDateTime().getHour(), res.getDateTime().getMinute()));
            map.put("dateTime", res.getDateTime().toString());
            map.put("createdBy", res.getCreatedBy() != null ? res.getCreatedBy() : "SELF");
            return map;
        }).toList();

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/api/reservations/{reservationId}")
    public ResponseEntity<Map<String, Object>> deleteMyReservation(
            @PathVariable Long reservationId,
            @AuthenticationPrincipal UserDetails principal) {
        User athlete = userService.findByUsername(principal.getUsername()).orElse(null);
        if (athlete == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            reservationService.deleteReservation(reservationId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Reservation deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
