package com.example.service;

import com.example.exception.ResourceNotFoundException;
import com.example.model.Room;
import com.example.repository.RoomRepository;
import com.example.repository.UsageLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {
    private final RoomRepository roomRepository;
    private final UsageLogRepository usageLogRepository;

    public RoomService(RoomRepository roomRepository, UsageLogRepository usageLogRepository) {
        this.roomRepository = roomRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found with id: " + id);
        }
        usageLogRepository.deleteByRoomId(id);
        roomRepository.deleteById(id);
    }

    public Room findByName(String name) {
        Room room = roomRepository.findByName(name);
        if (room == null) {
            throw new ResourceNotFoundException("Room not found with name: " + name);
        }
        return room;
    }
}