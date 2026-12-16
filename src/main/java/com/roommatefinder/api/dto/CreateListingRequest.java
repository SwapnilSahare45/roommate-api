package com.roommatefinder.api.dto;

import jakarta.validation.constraints.*;

public record CreateListingRequest(
        @NotBlank String ownerId,
        @Size(max = 2000) String description,
        @NotBlank @Size(max = 120) String areaName,
        @NotBlank @Size(max = 80) String city,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180.0") Double longitude,
        @NotNull @Positive Integer monthlyRent,
        Integer securityDeposit,
        @NotBlank @Size(max = 30) String roomType,
        Integer totalRooms,
        Integer availableSpots,
        @Size(max = 20) String genderPreference,
        @Size(max = 40) String occupationPreference,
        Boolean furnished,
        Boolean wifiAvailable,
        Boolean parkingAvailable
) {
}
