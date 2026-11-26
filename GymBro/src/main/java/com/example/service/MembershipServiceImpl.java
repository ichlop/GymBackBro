package com.example.service;

import com.example.model.*;
import com.example.repository.MembershipRepository;
import com.example.repository.UsageLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MembershipServiceImpl implements MembershipService {

    private static final Logger log = LoggerFactory.getLogger(MembershipServiceImpl.class);

    private final MembershipRepository membershipRepository;
    private final UsageLogRepository usageLogRepository;

    public MembershipServiceImpl(MembershipRepository membershipRepository, UsageLogRepository usageLogRepository) {
        this.membershipRepository = membershipRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Override
    @Transactional
    public Membership createMembership(User user, MembershipPackage membershipPackage, LocalDate startDate, LocalDate endDate) {
        log.info("Creating membership for user: {}, package: {}, startDate: {}, endDate: {}", 
                 user.getUsername(), membershipPackage.getName(), startDate, endDate);
        
        Membership membership = new Membership(user, membershipPackage, startDate, endDate);
        
        // Calculate number of months from start to end date
        long months = java.time.temporal.ChronoUnit.MONTHS.between(startDate, endDate);
        if (months == 0) months = 1; // Minimum 1 month
        
        // Multiply visits by number of months
        if (membership.getRemainingPilatesVisits() != null && membership.getRemainingPilatesVisits() > 0) {
            int totalPilates = membership.getRemainingPilatesVisits() * (int)months;
            membership.setRemainingPilatesVisits(totalPilates);
            log.info("Pilates visits: {} × {} months = {}", membershipPackage.getPilatesVisits(), months, totalPilates);
        }
        
        if (membership.getRemainingGroupVisits() != null && membership.getRemainingGroupVisits() > 0) {
            int totalGroup = membership.getRemainingGroupVisits() * (int)months;
            membership.setRemainingGroupVisits(totalGroup);
            log.info("Group visits: {} × {} months = {}", membershipPackage.getGroupPersonalVisits(), months, totalGroup);
        }
        
        return membershipRepository.save(membership);
    }

    @Override
    public Optional<Membership> getMembershipByUser(User user) {
        List<Membership> all = membershipRepository.findAllByUser(user);
        return all.stream()
                .max(java.util.Comparator.comparing(Membership::getEndDate));
    }

    @Override
    public Optional<Membership> getActiveMembershipByUser(User user) {
        List<Membership> activeMemberships = membershipRepository.findAllByUserAndStatus(user, MembershipStatus.ACTIVE);
        return activeMemberships.stream()
                .max(java.util.Comparator.comparing(Membership::getEndDate));
    }

    @Override
    public Optional<Membership> getMembershipById(Long membershipId) {
        return membershipRepository.findById(membershipId);
    }

    @Override
    public List<Membership> getMembershipsForUser(User user) {
        log.info("🔍 getMembershipsForUser called for user: {}", user.getUsername());
        List<Membership> memberships = membershipRepository.findAllActiveMemberships(user);
        log.info("🔍 Found {} active memberships", memberships.size());
        return memberships;
    }

    @Override
    @Transactional
    public Membership updateMembership(Long membershipId, Membership membership) {
        log.info("Updating membership: {}", membershipId);
        return membershipRepository.save(membership);
    }

    @Override
    @Transactional
    public void deleteMembership(Long membershipId) {
        log.info("Deleting membership: {}", membershipId);
        membershipRepository.deleteById(membershipId);
    }

    @Override
    public boolean isActiveMembership(User user) {
        Optional<Membership> membership = getActiveMembershipByUser(user);
        if (membership.isEmpty()) {
            return false;
        }
        return !membership.get().isExpired();
    }

    @Override
    public boolean hasMembershipExpired(User user) {
        Optional<Membership> membership = getMembershipByUser(user);
        return membership.isPresent() && membership.get().isExpired();
    }

    @Override
    public boolean membershipExpiresIn3Days(User user) {
        Optional<Membership> membership = getMembershipByUser(user);
        return membership.isPresent() && membership.get().expiresIn3Days();
    }

    @Override
    public boolean canUserUseRoom(User user, RoomType roomType) {
        // Get all active memberships for the user
        List<Membership> memberships = getMembershipsForUser(user);
        
        if (memberships.isEmpty()) {
            log.warn("User {} has no active membership", user.getUsername());
            return false;
        }
        
        // Check if ANY membership allows the user to use this room type
        for (Membership m : memberships) {
            if (!m.isExpired() && m.hasAvailableVisit(roomType)) {
                log.info("User {} can use {} room via membership {}", user.getUsername(), roomType, m.getId());
                return true;
            }
        }
        
        log.warn("User {} cannot use {} room - no valid membership", user.getUsername(), roomType);
        return false;
    }

    @Override
    public int getRemainingVisits(User user, RoomType roomType) {
        Optional<Membership> membership = getActiveMembershipByUser(user);
        
        if (membership.isEmpty()) {
            return 0;
        }
        
        Membership m = membership.get();
        
        if (roomType == RoomType.PILATES) {
            return m.getRemainingPilatesVisits() != null ? m.getRemainingPilatesVisits() : 0;
        } else if (roomType == RoomType.GROUP_PERSONAL) {
            return m.getRemainingGroupVisits() != null ? m.getRemainingGroupVisits() : 0;
        } else if (roomType == RoomType.OPENGYM) {
            // Open Gym είναι unlimited
            return m.getMembershipPackage().getUnlimitedOpengym() ? Integer.MAX_VALUE : 0;
        }
        
        return 0;
    }

    @Override
    @Transactional
    public void deductVisit(User user, RoomType roomType) {
        // Get all active memberships
        List<Membership> memberships = getMembershipsForUser(user);
        
        if (memberships.isEmpty()) {
            log.warn("Cannot deduct visit for user {} - no active membership", user.getUsername());
            return;
        }
        
        // Find the first membership that has available visits for this room type
        for (Membership m : memberships) {
            if (!m.isExpired() && m.hasAvailableVisit(roomType)) {
                m.deductVisit(roomType);
                membershipRepository.save(m);
                
                log.info("Deducted {} visit for user {} from membership {}. Remaining: {}", 
                         roomType, user.getUsername(), m.getId(),
                         roomType == RoomType.PILATES ? m.getRemainingPilatesVisits() : m.getRemainingGroupVisits());
                return;
            }
        }
        
        log.warn("Cannot deduct visit for user {} - no membership has available {} visits", user.getUsername(), roomType);
    }

    @Override
    public List<Membership> getExpiredMemberships() {
        return membershipRepository.findExpiredMemberships();
    }

    @Override
    public List<Membership> getMembershipsExpiringIn3Days() {
        return membershipRepository.findMembershipsExpiringIn3Days();
    }

    @Override
    @Transactional
    public void markAsExpired(Membership membership) {
        log.info("Marking membership {} as expired", membership.getId());
        membership.setStatus(MembershipStatus.EXPIRED);
        membershipRepository.save(membership);
    }

    @Override
    @Transactional
    public Membership assignPackage(User user, MembershipPackage membershipPackage, LocalDate startDate, MembershipDuration duration) {
        log.info("Assigning package {} to user {} for duration {}", 
                 membershipPackage.getName(), user.getUsername(), duration);
        
        // Υπολογίζουμε το end date βάσει της διάρκειας
        LocalDate endDate = startDate.plusMonths(duration.getMonths());
        
        // Check if there's an existing membership with the same package type
        List<Membership> existingMemberships = membershipRepository.findAllByUserAndStatus(user, MembershipStatus.ACTIVE);
        log.info("Found {} existing active memberships for user: {}", existingMemberships.size(), user.getUsername());
        
        for (Membership existing : existingMemberships) {
            // If same package type (e.g., both are Pilates-only), merge them
            if (isSamePackageType(existing.getMembershipPackage(), membershipPackage)) {
                log.info("✓ Found existing membership of SAME type. Merging packages...");
                log.info("  Existing: {} (ends: {})", existing.getMembershipPackage().getName(), existing.getEndDate());
                log.info("  New: {} (starts: {}, ends: {})", membershipPackage.getName(), startDate, endDate);
                
                // Extend the end date
                LocalDate newEndDate = existing.getEndDate().isBefore(endDate) ? endDate : existing.getEndDate().plusMonths(duration.getMonths());
                existing.setEndDate(newEndDate);
                log.info("  Extended end date to: {}", newEndDate);
                
                // Add visits if applicable
                if (membershipPackage.getPilatesVisits() != null) {
                    int currentPilates = existing.getRemainingPilatesVisits() != null ? existing.getRemainingPilatesVisits() : 0;
                    int newTotal = currentPilates + membershipPackage.getPilatesVisits();
                    existing.setRemainingPilatesVisits(newTotal);
                    log.info("  Added Pilates visits: {} + {} = {}", currentPilates, membershipPackage.getPilatesVisits(), newTotal);
                }
                
                if (membershipPackage.getGroupPersonalVisits() != null) {
                    int currentGroup = existing.getRemainingGroupVisits() != null ? existing.getRemainingGroupVisits() : 0;
                    int newTotal = currentGroup + membershipPackage.getGroupPersonalVisits();
                    existing.setRemainingGroupVisits(newTotal);
                    log.info("  Added Group visits: {} + {} = {}", currentGroup, membershipPackage.getGroupPersonalVisits(), newTotal);
                }
                
                Membership saved = membershipRepository.save(existing);
                log.info("✓ Membership merged and saved (id: {})", saved.getId());
                return saved;
            }
        }
        
        // No matching package type found, create a new membership
        log.info("✗ No matching package type found. Creating NEW membership.");
        log.info("  Package details - Pilates: {}, Group: {}, OpenGym: {}", 
                 membershipPackage.getPilatesVisits(), 
                 membershipPackage.getGroupPersonalVisits(),
                 membershipPackage.getUnlimitedOpengym());
        Membership newMembership = createMembership(user, membershipPackage, startDate, endDate);
        log.info("✓ New membership created (id: {})", newMembership.getId());
        return newMembership;
    }
    
    /**
     * Check if two packages are of the same type
     * (e.g., both are Pilates-only, or both have the same combination of services)
     */
    private boolean isSamePackageType(MembershipPackage pkg1, MembershipPackage pkg2) {
        // Check if both have the same services
        boolean pkg1HasPilates = pkg1.getPilatesVisits() != null && pkg1.getPilatesVisits() > 0;
        boolean pkg2HasPilates = pkg2.getPilatesVisits() != null && pkg2.getPilatesVisits() > 0;
        
        boolean pkg1HasGroup = pkg1.getGroupPersonalVisits() != null && pkg1.getGroupPersonalVisits() > 0;
        boolean pkg2HasGroup = pkg2.getGroupPersonalVisits() != null && pkg2.getGroupPersonalVisits() > 0;
        
        boolean pkg1HasGym = pkg1.getUnlimitedOpengym() != null && pkg1.getUnlimitedOpengym();
        boolean pkg2HasGym = pkg2.getUnlimitedOpengym() != null && pkg2.getUnlimitedOpengym();
        
        boolean sameType = (pkg1HasPilates == pkg2HasPilates) && 
                          (pkg1HasGroup == pkg2HasGroup) && 
                          (pkg1HasGym == pkg2HasGym);
        
        log.debug("Comparing packages - {} vs {} | Pilates: {} vs {} | Group: {} vs {} | Gym: {} vs {} | Same: {}",
                  pkg1.getName(), pkg2.getName(),
                  pkg1HasPilates, pkg2HasPilates,
                  pkg1HasGroup, pkg2HasGroup,
                  pkg1HasGym, pkg2HasGym,
                  sameType);
        
        return sameType;
    }
}
