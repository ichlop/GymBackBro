package com.example.repository;

import com.example.model.Room;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Room findByName(String name);

    @Modifying
    @Transactional
    @Query("DELETE FROM Room r WHERE r.id = :id")
    void deleteRoom(@Param("id") Long id);

    boolean existsByName(String name);
}
