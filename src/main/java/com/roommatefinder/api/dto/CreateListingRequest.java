package com.roommatefinder.api.dto;

import jakarta.validation.constraints.*;

public record CreateListingRequest(
        @NotBlank String title,
        @NotBlank String areaName,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        @NotNull @Positive Integer monthlyRent
) {
}
