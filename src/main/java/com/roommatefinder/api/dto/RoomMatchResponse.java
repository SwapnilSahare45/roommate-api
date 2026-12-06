package com.roommatefinder.api.dto;

public record RoomMatchResponse(
        String id,
        String title,
        String areaName,
        Integer monthlyRent,
        double distanceMeters,
        int matchScore
) {
}
