package com.example.repository;

import com.example.model.Membership;
import com.example.model.MembershipStatus;
import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {
    Optional<Membership> findByUser(User user);
    Optional<Membership> findByUserAndStatus(User user, MembershipStatus status);
    List<Membership> findAllByUser(User user);
    List<Membership> findAllByUserAndStatus(User user, MembershipStatus status);
    
    @Query("SELECT m FROM Membership m WHERE m.user = :user AND m.status = 'ACTIVE' AND m.endDate >= CURRENT_DATE")
    List<Membership> findAllActiveMemberships(User user);
    
    @Query("SELECT m FROM Membership m WHERE m.endDate <= CURRENT_DATE AND m.status = 'ACTIVE'")
    List<Membership> findExpiredMemberships();
    
    @Query(value = "SELECT * FROM memberships m WHERE m.end_date > CURDATE() AND m.end_date <= DATE_ADD(CURDATE(), INTERVAL 3 DAY) AND m.status = 'ACTIVE'", 
           nativeQuery = true)
    List<Membership> findMembershipsExpiringIn3Days();

    @Modifying
    @Transactional
    @Query("DELETE FROM Membership m WHERE m.user = :user")
    void deleteByUser(User user);
}
