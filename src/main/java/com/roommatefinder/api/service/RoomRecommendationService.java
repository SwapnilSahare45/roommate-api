package com.roommatefinder.api.service;

import com.roommatefinder.api.dto.CreateListingRequest;
import com.roommatefinder.api.dto.RoomMatchResponse;
import com.roommatefinder.api.entity.RoomListing;
import com.roommatefinder.api.exception.ResourceNotFoundException;
import com.roommatefinder.api.repository.RoomListingRepository;
import com.roommatefinder.api.util.GeoDistanceUtil;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class RoomRecommendationService {
    private final RoomListingRepository repository;

    public RoomRecommendationService(RoomListingRepository repository) {
        this.repository = repository;
    }

    public RoomMatchResponse createListing(CreateListingRequest req) {
        RoomListing listing = new RoomListing();
        listing.setTitle(req.title());
        listing.setAreaName(req.areaName());
        listing.setLatitude(req.latitude());
        listing.setLongitude(req.longitude());
        listing.setMonthlyRent(req.monthlyRent());
        listing.setAvailable(true);

        RoomListing saved = repository.save(listing);
        return new RoomMatchResponse(saved.getId(), saved.getTitle(), saved.getAreaName(), saved.getMonthlyRent(), 0.0, 100);
    }

    public RoomListing getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
    }

    public List<RoomMatchResponse> searchNearby(double lat, double lon, double radiusMeters, Integer maxRent) {
        return repository.findByAvailableTrue().stream()
                .filter(room -> maxRent == null || room.getMonthlyRent() <= maxRent)
                .map(room -> {
                    double dist = GeoDistanceUtil.distanceMeters(lat, lon, room.getLatitude(), room.getLongitude());
                    return new Candidate(room, dist);
                })
                .filter(c -> c.distanceMeters() <= radiusMeters)
                .map(c -> {
                    double proximityRatio = Math.max(0.0, 1.0 - (c.distanceMeters() / radiusMeters));
                    double budgetRatio = (maxRent == null || maxRent <= 0)
                            ? 1.0
                            : Math.max(0.0, 1.0 - ((double) c.room().getMonthlyRent() / maxRent) * 0.5);
                    int score = (int) Math.round((proximityRatio * 0.7 + budgetRatio * 0.3) * 100);

                    return new RoomMatchResponse(
                            c.room().getId(),
                            c.room().getTitle(),
                            c.room().getAreaName(),
                            c.room().getMonthlyRent(),
                            Math.round(c.distanceMeters() * 10.0) / 10,
                            score
                    );
                })
                .sorted(Comparator.comparingInt(RoomMatchResponse::matchScore).reversed())
                .toList();
    }

    private record Candidate(RoomListing room, double distanceMeters) {
    }
}
