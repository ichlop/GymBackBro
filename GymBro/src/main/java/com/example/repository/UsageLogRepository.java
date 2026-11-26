package com.example.repository;

import com.example.model.Membership;
import com.example.model.Room;
import com.example.model.RoomType;
import com.example.model.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {
    List<UsageLog> findByMembership(Membership membership);
    List<UsageLog> findByMembershipAndVisitDate(Membership membership, LocalDate visitDate);
    List<UsageLog> findByMembershipAndRoomType(Membership membership, RoomType roomType);
    
    @Query("SELECT u FROM UsageLog u WHERE u.membership = ?1 AND MONTH(u.visitDate) = ?2 AND YEAR(u.visitDate) = ?3")
    List<UsageLog> findByMembershipAndMonthYear(Membership membership, int month, int year);
    
    Optional<UsageLog> findByMembershipAndRoomAndVisitDate(Membership membership, Room room, LocalDate visitDate);

    @Modifying
    @Transactional
    @Query("DELETE FROM UsageLog u WHERE u.membership = :membership")
    void deleteByMembership(Membership membership);

    @Modifying
    @Transactional
    @Query("DELETE FROM UsageLog u WHERE u.room.id = :roomId")
    void deleteByRoomId(Long roomId);
}
