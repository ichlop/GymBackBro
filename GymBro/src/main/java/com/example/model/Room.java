package com.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "rooms", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
public class Room {
    // ----- GETTERS & SETTERS -----
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private int capacity; // 1-6 άτομα

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType roomType = RoomType.OPENGYM; // Default value

    @Lob
    private String description;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Reservation> reservations;

    public Room() {}

    @JsonCreator
    public Room(@JsonProperty("name") String name,
                @JsonProperty("capacity") int capacity,
                @JsonProperty("description") String description) {
        this.name = name;
        this.capacity = capacity;
        this.description = description;
        this.roomType = RoomType.OPENGYM; // Default
    }

    public Room(String name, int capacity, String description, RoomType roomType) {
        this.name = name;
        this.capacity = capacity;
        this.description = description;
        this.roomType = roomType;
    }

}
