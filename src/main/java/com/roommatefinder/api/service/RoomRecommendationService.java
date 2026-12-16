package com.roommatefinder.api.service;

import com.roommatefinder.api.dto.CreateListingRequest;
import com.roommatefinder.api.dto.RoomMatchResponse;
import com.roommatefinder.api.entity.RoomListing;
import com.roommatefinder.api.entity.User;
import com.roommatefinder.api.exception.ResourceNotFoundException;
import com.roommatefinder.api.repository.RoomListingRepository;
import com.roommatefinder.api.repository.UserRepository;
import com.roommatefinder.api.util.GeoDistanceUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomRecommendationService {

    private final RoomListingRepository roomListingRepository;
    private final UserRepository userRepository;

    public RoomRecommendationService(RoomListingRepository roomListingRepository, UserRepository userRepository) {
        this.roomListingRepository = roomListingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RoomMatchResponse createListing(CreateListingRequest req) {

        User owner = userRepository.findById(req.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + req.ownerId()));

        RoomListing listing = RoomListing.builder()
                .owner(owner)
                .description(req.description() != null ? req.description().trim() : null)
                .areaName(req.areaName().trim())
                .city(req.city().trim())
                .latitude(req.latitude())
                .longitude(req.longitude())
                .monthlyRent(req.monthlyRent())
                .securityDeposit(req.securityDeposit())
                .roomType(req.roomType().trim().toUpperCase())
                .totalRooms(req.totalRooms())
                .availableSpots(req.availableSpots() != null ? req.availableSpots() : 1)
                .genderPreference(
                        req.genderPreference() != null && !req.genderPreference().isBlank()
                                ? req.genderPreference().trim().toUpperCase()
                                : "ANY")
                .occupationPreference(
                        req.occupationPreference() != null && !req.occupationPreference().isBlank()
                                ? req.occupationPreference().trim().toUpperCase()
                                : null)
                .furnished(req.furnished() != null ? req.furnished() : false)
                .wifiAvailable(req.wifiAvailable() != null ? req.wifiAvailable() : false)
                .parkingAvailable(req.parkingAvailable() != null ? req.parkingAvailable() : false)
                .available(true)
                .build();

        RoomListing saved = roomListingRepository.save(listing);
        return toMatchResponse(saved, 0.0, 100);
    }

    public RoomListing getById(String id) {
        return roomListingRepository.
                findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
    }

    public List<RoomMatchResponse> searchNearby(
            double lat, double lon, double radiusMeters, Integer maxRent) {
        validateSearchParams(lat, lon, radiusMeters, maxRent);

        List<RoomListing> candidates = maxRent != null
                ? roomListingRepository.findByAvailableTrueAndMonthlyRentLessThanEqual(maxRent)
                : roomListingRepository.findByAvailableTrue();

        return candidates.stream()
                .filter(room -> room.getLatitude() != null && room.getLongitude() != null)
                .map(room -> {
                    double dist = GeoDistanceUtil.distanceMeters(
                            lat, lon, room.getLatitude(), room.getLongitude());
                    return new Candidate(room, dist);
                })
                .filter(c -> c.distanceMeters() <= radiusMeters)
                .map(c -> {
                    double proximityRatio = Math.max(0.0, 1.0 - (c.distanceMeters() / radiusMeters));
                    double budgetRatio = (maxRent == null || maxRent <= 0)
                            ? 1.0
                            : Math.max(0.0, 1.0 - ((double) c.room().getMonthlyRent() / maxRent) * 0.5);
                    int score = (int) Math.round((proximityRatio * 0.7 + budgetRatio * 0.3) * 100);
                    double roundedDistance = Math.round(c.distanceMeters() * 10.0) / 10.0;

                    return toMatchResponse(c.room(), roundedDistance, score);
                })
                .sorted(Comparator.comparingInt(RoomMatchResponse::matchScore).reversed())
                .toList();
    }

    private RoomMatchResponse toMatchResponse(RoomListing room, double distanceMeters, int matchScore) {
        String summary = (room.getDescription() != null && !room.getDescription().isBlank())
                ? room.getDescription()
                : room.getRoomType() + " in " + room.getAreaName();

        return new RoomMatchResponse(
                room.getId(),
                summary,
                room.getAreaName(),
                room.getCity(),
                room.getRoomType(),
                room.getMonthlyRent(),
                distanceMeters,
                matchScore);
    }

    private void validateSearchParams(double lat, double lon, double radiusMeters, Integer maxRent) {
        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            throw new IllegalArgumentException("Latitude or longitude is out of valid range");
        }
        if (radiusMeters <= 0.0 || Double.isNaN(radiusMeters) || Double.isInfinite(radiusMeters)) {
            throw new IllegalArgumentException("radiusMeters must be greater than 0");
        }
        if (maxRent != null && maxRent < 0) {
            throw new IllegalArgumentException("maxRent cannot be negative");
        }
    }

    private record Candidate(RoomListing room, double distanceMeters) {
    }

}
