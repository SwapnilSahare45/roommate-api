package com.roommatefinder.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "room-listings")
public class RoomListing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String areaName;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    private Integer monthlyRent;

    @Column(nullable = false)
    private boolean available = true;

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAreaName() {
        return areaName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Integer getMonthlyRent() {
        return monthlyRent;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void setMonthlyRent(Integer monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
