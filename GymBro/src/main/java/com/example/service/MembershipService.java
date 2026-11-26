package com.example.service;

import com.example.model.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface για τη διαχείριση των memberships
 */
public interface MembershipService {
    
    // Membership CRUD
    Membership createMembership(User user, MembershipPackage membershipPackage, LocalDate startDate, LocalDate endDate);
    Optional<Membership> getMembershipByUser(User user);
    Optional<Membership> getActiveMembershipByUser(User user);
    Optional<Membership> getMembershipById(Long membershipId);
    List<Membership> getMembershipsForUser(User user);
    Membership updateMembership(Long membershipId, Membership membership);
    void deleteMembership(Long membershipId);
    
    // Membership Status
    boolean isActiveMembership(User user);
    boolean hasMembershipExpired(User user);
    boolean membershipExpiresIn3Days(User user);
    
    // Visit Checking
    boolean canUserUseRoom(User user, RoomType roomType);
    int getRemainingVisits(User user, RoomType roomType);
    
    // Visit Deduction
    void deductVisit(User user, RoomType roomType);
    
    // Expiration Management
    List<Membership> getExpiredMemberships();
    List<Membership> getMembershipsExpiringIn3Days();
    void markAsExpired(Membership membership);
    
    // Membership Package Management
    Membership assignPackage(User user, MembershipPackage membershipPackage, LocalDate startDate, MembershipDuration duration);
}
