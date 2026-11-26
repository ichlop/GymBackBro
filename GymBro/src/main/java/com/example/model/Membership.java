package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity που αντιπροσωπεύει το ενεργό membership ενός αθλητή.
 * Κάθε User έχει το πολύ ένα ενεργό membership.
 */
@Entity
@Table(name = "memberships")
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "package_id", nullable = false)
    private MembershipPackage membershipPackage;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MembershipStatus status = MembershipStatus.ACTIVE;

    // Remaining visits (όσο δεν είναι unlimited)
    @Column(name = "remaining_pilates_visits")
    private Integer remainingPilatesVisits;

    @Column(name = "remaining_group_visits")
    private Integer remainingGroupVisits;

    // Open Gym είναι unlimited, δεν έχει counter

    @OneToMany(mappedBy = "membership", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<UsageLog> usageLogs = new ArrayList<>();

    // Constructors
    public Membership() {
    }

    public Membership(User user, MembershipPackage membershipPackage, LocalDate startDate, LocalDate endDate) {
        this.user = user;
        this.membershipPackage = membershipPackage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = MembershipStatus.ACTIVE;
        
        // Αρχικοποίηση των remaining visits
        this.remainingPilatesVisits = membershipPackage.getPilatesVisits();
        this.remainingGroupVisits = membershipPackage.getGroupPersonalVisits();
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public MembershipPackage getMembershipPackage() {
        return membershipPackage;
    }

    public void setMembershipPackage(MembershipPackage membershipPackage) {
        this.membershipPackage = membershipPackage;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setStatus(MembershipStatus status) {
        this.status = status;
    }

    public Integer getRemainingPilatesVisits() {
        return remainingPilatesVisits;
    }

    public void setRemainingPilatesVisits(Integer remainingPilatesVisits) {
        this.remainingPilatesVisits = remainingPilatesVisits;
    }

    public Integer getRemainingGroupVisits() {
        return remainingGroupVisits;
    }

    public void setRemainingGroupVisits(Integer remainingGroupVisits) {
        this.remainingGroupVisits = remainingGroupVisits;
    }

    public List<UsageLog> getUsageLogs() {
        return usageLogs;
    }

    public void setUsageLogs(List<UsageLog> usageLogs) {
        this.usageLogs = usageLogs;
    }

    // Business Methods
    /**
     * Αφαιρεί μια επίσκεψη από τον συγκεκριμένο τύπο δωματίου
     */
    public void deductVisit(RoomType roomType) {
        if (roomType == RoomType.PILATES && remainingPilatesVisits != null && remainingPilatesVisits > 0) {
            remainingPilatesVisits--;
        } else if (roomType == RoomType.GROUP_PERSONAL && remainingGroupVisits != null && remainingGroupVisits > 0) {
            remainingGroupVisits--;
        }
        // Open Gym δεν αφαιρείται γιατί είναι unlimited
    }

    /**
     * Ελέγχει αν έχει διαθέσιμες επισκέψεις για τον τύπο δωματίου
     */
    public boolean hasAvailableVisit(RoomType roomType) {
        if (roomType == RoomType.PILATES) {
            return remainingPilatesVisits != null && remainingPilatesVisits > 0;
        } else if (roomType == RoomType.GROUP_PERSONAL) {
            return remainingGroupVisits != null && remainingGroupVisits > 0;
        } else if (roomType == RoomType.OPENGYM) {
            return membershipPackage.getUnlimitedOpengym();
        }
        return false;
    }

    /**
     * Ελέγχει αν το membership έχει λήξει
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(endDate);
    }

    /**
     * Ελέγχει αν το membership λήγει σε 3 ημέρες
     */
    public boolean expiresIn3Days() {
        LocalDate thresholdDate = LocalDate.now().plusDays(3);
        return LocalDate.now().isBefore(endDate) && endDate.isBefore(thresholdDate) || endDate.equals(thresholdDate);
    }
}
