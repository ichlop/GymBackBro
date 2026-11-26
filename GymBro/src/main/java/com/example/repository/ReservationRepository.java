package com.example.repository;

import com.example.model.Reservation;
import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.room.id = :roomId AND FUNCTION('DATE', r.dateTime) = :date")
    List<Reservation> findByRoomAndDate(Long roomId, LocalDate date);

    long countByRoomIdAndDateTime(Long roomId, LocalDateTime dateTime);

    boolean existsByRoomIdAndDateTime(Long roomId, LocalDateTime dateTime);

    @Query("SELECT r FROM Reservation r WHERE r.user = :user ORDER BY r.dateTime ASC")
    List<Reservation> findByUser(User user);

    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND FUNCTION('DATE', r.dateTime) = :date")
    List<Reservation> findByUserAndDate(User user, LocalDate date);

    @Modifying
    @Transactional
    @Query("DELETE FROM Reservation r WHERE r.user = :user")
    void deleteByUser(User user);
}
