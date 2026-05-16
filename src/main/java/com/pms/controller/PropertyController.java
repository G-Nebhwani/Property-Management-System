package com.pms.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pms.dto.ApiResponse;
import com.pms.dto.PropertyDTO;
import com.pms.entity.User;
import com.pms.enums.ListingType;
import com.pms.enums.PropertyType;
import com.pms.repository.UserRepository;
import com.pms.service.impl.PropertyServiceImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyServiceImpl propertyService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse.PagedResponse<PropertyDTO>>> getAllProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.getAllProperties(page, size, sortBy)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<ApiResponse.PagedResponse<PropertyDTO>>> searchProperties(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) PropertyType propertyType,
            @RequestParam(required = false) ListingType listingType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) Boolean isFurnished,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.searchProperties(city, propertyType, listingType,
                        minPrice, maxPrice, bedrooms, isFurnished,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<PropertyDTO>>> getFeaturedProperties() {
        return ResponseEntity.ok(ApiResponse.success(propertyService.getFeaturedProperties()));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<PropertyDTO>>> getNearbyProperties(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "10.0") Double radius) {
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.getNearbyProperties(lat, lng, radius)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PropertyDTO>> getPropertyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(propertyService.getPropertyById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<PropertyDTO>> createProperty(
            @Valid @RequestBody PropertyDTO propertyDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        PropertyDTO created = propertyService.createPropertyFull(propertyDTO, owner.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Property submitted for approval"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<PropertyDTO>> updateProperty(
            @PathVariable Long id,
            @RequestBody PropertyDTO propertyDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.updateProperty(id, propertyDTO, owner.getId()), "Property updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProperty(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        propertyService.deleteProperty(id, owner.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Property deleted"));
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> uploadImages(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        propertyService.uploadImages(id, files, owner.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Images uploaded successfully"));
    }

    @DeleteMapping("/{propertyId}/images/{imageId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        propertyService.deleteImage(propertyId, imageId, owner.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Image deleted"));
    }

    @PostMapping("/{id}/favorites")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Void>> addToFavorites(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        propertyService.addToFavorites(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Added to favorites"));
    }

    @DeleteMapping("/{id}/favorites")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Void>> removeFromFavorites(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        propertyService.removeFromFavorites(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Removed from favorites"));
    }

    @GetMapping("/favorites")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<PropertyDTO>>> getFavorites(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(ApiResponse.success(propertyService.getFavoriteProperties(user.getId())));
    }

    @GetMapping("/my-listings")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<ApiResponse.PagedResponse<PropertyDTO>>> getMyListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        User owner = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.getOwnerProperties(owner.getId(),
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }
}
