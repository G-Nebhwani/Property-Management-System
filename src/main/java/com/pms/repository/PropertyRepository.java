package com.pms.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pms.entity.Property;
import com.pms.enums.ListingType;
import com.pms.enums.PropertyStatus;
import com.pms.enums.PropertyType;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {

    Page<Property> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Property> findByStatus(PropertyStatus status, Pageable pageable);

    Page<Property> findByCityIgnoreCaseAndStatus(String city, PropertyStatus status, Pageable pageable);

    @Query("SELECT p FROM Property p WHERE p.status = 'AVAILABLE' AND " +
           "(:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:propertyType IS NULL OR p.propertyType = :propertyType) AND " +
           "(:listingType IS NULL OR p.listingType = :listingType) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:bedrooms IS NULL OR p.bedrooms >= :bedrooms) AND " +
           "(:isFurnished IS NULL OR p.isFurnished = :isFurnished)")
    Page<Property> searchProperties(
        @Param("city") String city,
        @Param("propertyType") PropertyType propertyType,
        @Param("listingType") ListingType listingType,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("bedrooms") Integer bedrooms,
        @Param("isFurnished") Boolean isFurnished,
        Pageable pageable
    );

    @Query("SELECT p FROM Property p WHERE p.status = 'AVAILABLE' AND " +
           "(6371 * acos(cos(radians(:lat)) * cos(radians(p.latitude)) * cos(radians(p.longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(p.latitude)))) < :radiusKm")
    List<Property> findNearbyProperties(
        @Param("lat") Double latitude,
        @Param("lng") Double longitude,
        @Param("radiusKm") Double radiusKm
    );

    @Modifying
    @Query("UPDATE Property p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    void incrementViewCount(@Param("id") Long id);

    @Query("SELECT COUNT(p) FROM Property p WHERE p.status = :status")
    Long countByStatus(PropertyStatus status);

    List<Property> findTop6ByStatusOrderByCreatedAtDesc(PropertyStatus status);

    // Admin: get all properties regardless of status, with optional status filter
    @Query("SELECT p FROM Property p WHERE (:status IS NULL OR p.status = :status) ORDER BY p.createdAt DESC")
    Page<Property> findAllByOptionalStatus(@Param("status") PropertyStatus status, Pageable pageable);
}
