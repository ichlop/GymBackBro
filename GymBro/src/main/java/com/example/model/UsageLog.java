package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity που καταγράφει κάθε χρήση του membership.
 * Αυτό δεν σημαίνει ότι η επίσκεψη έχει αφαιρεθεί - μόνο όταν ο admin
 * σημειώσει παρουσία/απουσία.
 */
@Entity
@Table(name = "usage_logs")
public class UsageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "membership_id", nullable = false)
    @JsonIgnore
    private Membership membership;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private LocalDate visitDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType roomType;

    // Status της χρήσης: RESERVED, PRESENT, ABSENT, CANCELLED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UsageStatus status = UsageStatus.RESERVED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column
    private LocalDateTime updatedAt;

    // Constructors
    public UsageLog() {
    }

    public UsageLog(Membership membership, Room room, LocalDate visitDate, RoomType roomType) {
        this.membership = membership;
        this.room = room;
        this.visitDate = visitDate;
        this.roomType = roomType;
        this.status = UsageStatus.RESERVED;
        this.createdAt = LocalDateTime.now();
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public UsageStatus getStatus() {
        return status;
    }

    public void setStatus(UsageStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Enum για τη κατάσταση της χρήσης
     */
    public enum UsageStatus {
        RESERVED("Κράτηση"),
        PRESENT("Παρών"),
        ABSENT("Απών"),
        CANCELLED("Ακυρώθηκε");

        private final String displayName;

        UsageStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
