package com.roommatefinder.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "room_listings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomListing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 120)
    private String areaName;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    private Integer monthlyRent;

    private Integer securityDeposit;

    @Column(nullable = false, length = 30)
    private String roomType; // e.g., SINGLE, SHARED, 1BHK, 2BHK

    private Integer totalRooms;

    @Column(nullable = false)
    @Builder.Default
    private Integer availableSpots = 1;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String genderPreference = "ANY"; // e.g., MALE, FEMALE, ANY

    @Column(length = 40)
    private String occupationPreference; // e.g., STUDENT, WORKING_PROFESSIONAL, ANY

    @Column(nullable = false)
    @Builder.Default
    private Boolean furnished = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean wifiAvailable = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean parkingAvailable = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean available = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

}
