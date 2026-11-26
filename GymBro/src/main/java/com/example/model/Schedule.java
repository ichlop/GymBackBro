package com.example.model;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mainschedule")
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Day day;  // Enum: ΔΕΥΤΕΡΑ, ΤΡΙΤΗ, κλπ

    private String hour;  // "08:00", "09:00", κλπ
    private String activity;  // Περιεχόμενο κελιού

    public Schedule(Day day, String hour) {
        this.day = day;
        this.hour = hour;
    }
}