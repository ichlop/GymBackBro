package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private LocalDateTime dateTime; // Πότε γίνεται η κράτηση

    @Column(nullable = true)
    private String createdBy; // Ποιος δημιούργησε την κράτηση (π.χ. "ADMIN" ή "SELF")

    public Reservation() {}

    public Reservation(User user, Room room, LocalDateTime dateTime) {
        this.user = user;
        this.room = room;
        this.dateTime = dateTime;
        this.createdBy = "SELF";
    }

    public Reservation(User user, Room room, LocalDateTime dateTime, String createdBy) {
        this.user = user;
        this.room = room;
        this.dateTime = dateTime;
        this.createdBy = createdBy;
    }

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

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}