package com.roommatefinder.api.dto;

public record RoomMatchResponse(
        String id,
        String summary,
        String areaName,
        String city,
        String roomType,
        Integer monthlyRent,
        double distanceMeters,
        int matchScore
) {
}
