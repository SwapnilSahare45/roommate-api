package com.roommatefinder.api.controller;

import com.roommatefinder.api.dto.CreateListingRequest;
import com.roommatefinder.api.dto.RoomMatchResponse;
import com.roommatefinder.api.entity.RoomListing;
import com.roommatefinder.api.service.RoomRecommendationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRecommendationService service;

    public RoomController(RoomRecommendationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomMatchResponse create(@Valid @RequestBody CreateListingRequest req) {
        return service.createListing(req);
    }

    @GetMapping("/{id}")
    public RoomListing getById(@PathVariable String id){
        return service.getById(id);
    }

    @GetMapping("/search")
    public List<RoomMatchResponse> search(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1000") double radiusMeters,
            @RequestParam(required = false) Integer maxRent
    ) {
        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            throw new IllegalArgumentException("Latitude or longitude is out of valid range");
        }
        if (radiusMeters <= 0) {
            throw new IllegalArgumentException("radiusMeters must be greater than 0");
        }
        if (maxRent != null && maxRent < 0) {
            throw new IllegalArgumentException("maxRent cannot be negative");
        }
        return service.searchNearby(lat, lon, radiusMeters, maxRent);
    }
}
