package com.pms.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.pms.dto.ApiResponse;
import com.pms.dto.PropertyDTO;
import com.pms.enums.ListingType;
import com.pms.enums.PropertyStatus;
import com.pms.enums.PropertyType;

public interface PropertyService {
    PropertyDTO createProperty(PropertyDTO.PropertyImageDTO imageDTO, Long ownerId);
    PropertyDTO getPropertyById(Long id);
    PropertyDTO updateProperty(Long id, PropertyDTO propertyDTO, Long ownerId);
    void deleteProperty(Long id, Long ownerId);
    ApiResponse.PagedResponse<PropertyDTO> getAllProperties(int page, int size, String sortBy);
    ApiResponse.PagedResponse<PropertyDTO> getAllPropertiesForAdmin(PropertyStatus status, int page, int size);
    ApiResponse.PagedResponse<PropertyDTO> searchProperties(String city, PropertyType type, ListingType listingType,
        BigDecimal minPrice, BigDecimal maxPrice, Integer bedrooms, Boolean isFurnished, Pageable pageable);
    ApiResponse.PagedResponse<PropertyDTO> getOwnerProperties(Long ownerId, Pageable pageable);
    PropertyDTO approveProperty(Long id);
    PropertyDTO rejectProperty(Long id, String reason);
    List<PropertyDTO> getNearbyProperties(Double lat, Double lng, Double radiusKm);
    List<PropertyDTO> getFeaturedProperties();
    void uploadImages(Long propertyId, List<MultipartFile> files, Long ownerId);
    void deleteImage(Long propertyId, Long imageId, Long ownerId);
    void addToFavorites(Long propertyId, Long userId);
    void removeFromFavorites(Long propertyId, Long userId);
    List<PropertyDTO> getFavoriteProperties(Long userId);
}
