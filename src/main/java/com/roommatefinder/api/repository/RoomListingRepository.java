package com.roommatefinder.api.repository;

import com.roommatefinder.api.entity.RoomListing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomListingRepository extends JpaRepository<RoomListing, String> {

    List<RoomListing> findByAvailableTrue();

    List<RoomListing> findByAvailableTrueAndMonthlyRentLessThanEqual(Integer maxRent);

    List<RoomListing> findByOwnerId(String ownerId);

}
