package com.example.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entity για τα membership packages που προσφέρει το γυμναστήριο.
 * Παραδείγματα:
 * - Pilates 4 visits/month
 * - Pilates 8 + Group 8 + Unlimited Open Gym
 * - Pure Open Gym
 */
@Entity
@Table(name = "membership_packages")
public class MembershipPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;  // π.χ. "Pilates 8 + Group 4"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MembershipType membershipType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MembershipDuration duration;

    @Column(nullable = false)
    private BigDecimal price;

    // Pilates visits (nullable if not included)
    @Column(name = "pilates_visits")
    private Integer pilatesVisits;

    // Group Personal visits (nullable if not included)
    @Column(name = "group_personal_visits")
    private Integer groupPersonalVisits;

    // Open Gym: true = unlimited, false = not included
    @Column(name = "unlimited_opengym", nullable = false)
    private Boolean unlimitedOpengym = false;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private Boolean active = true;

    // Constructors
    public MembershipPackage() {
    }

    public MembershipPackage(String name, MembershipType membershipType, MembershipDuration duration, 
                             BigDecimal price, Integer pilatesVisits, Integer groupPersonalVisits, 
                             Boolean unlimitedOpengym, String description) {
        this.name = name;
        this.membershipType = membershipType;
        this.duration = duration;
        this.price = price;
        this.pilatesVisits = pilatesVisits;
        this.groupPersonalVisits = groupPersonalVisits;
        this.unlimitedOpengym = unlimitedOpengym;
        this.description = description;
        this.active = true;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
    }

    public MembershipDuration getDuration() {
        return duration;
    }

    public void setDuration(MembershipDuration duration) {
        this.duration = duration;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getPilatesVisits() {
        return pilatesVisits;
    }

    public void setPilatesVisits(Integer pilatesVisits) {
        this.pilatesVisits = pilatesVisits;
    }

    public Integer getGroupPersonalVisits() {
        return groupPersonalVisits;
    }

    public void setGroupPersonalVisits(Integer groupPersonalVisits) {
        this.groupPersonalVisits = groupPersonalVisits;
    }

    public Boolean getUnlimitedOpengym() {
        return unlimitedOpengym;
    }

    public void setUnlimitedOpengym(Boolean unlimitedOpengym) {
        this.unlimitedOpengym = unlimitedOpengym;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
