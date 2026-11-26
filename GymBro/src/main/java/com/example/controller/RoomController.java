package com.example.controller;

import com.example.model.Room;
import com.example.repository.RoomRepository;
import com.example.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API for room lookups and deletion. All endpoints require ADMIN
 * authority (see SecurityConfig). Error handling for "not found" cases is
 * delegated to {@link com.example.exception.GlobalExceptionHandler} via
 * {@link com.example.exception.ResourceNotFoundException}.
 */
@RestController
@RequestMapping("/room")
public class RoomController {

    private final RoomRepository roomRepository;
    private final RoomService roomService;

    public RoomController(RoomRepository roomRepository, RoomService roomService) {
        this.roomRepository = roomRepository;
        this.roomService = roomService;
    }

    @GetMapping("/list")
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomRepository.findAll());
    }

    @GetMapping("/details")
    public ResponseEntity<Map<String, Object>> getRoomDetails(@RequestParam String name) {
        Room room = roomService.findByName(name);
        return ResponseEntity.ok(Map.of(
                "id", room.getId(),
                "name", room.getName(),
                "capacity", room.getCapacity()
        ));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok().build();
    }
}