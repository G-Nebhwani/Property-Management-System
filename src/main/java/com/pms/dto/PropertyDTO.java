package com.pms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.pms.enums.ListingType;
import com.pms.enums.PropertyStatus;
import com.pms.enums.PropertyType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDTO {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String addressLine;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private Double latitude;
    private Double longitude;
    private PropertyType propertyType;
    private ListingType listingType;
    private PropertyStatus status;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer parkingSpaces;
    private BigDecimal areaSize;
    private Boolean isFurnished;
    private Boolean hasGarden;
    private Boolean hasPool;
    private Boolean hasGym;
    private Boolean hasSecurity;
    private Integer yearBuilt;
    private Double averageRating;
    private Integer totalReviews;
    private Integer viewCount;
    private UserDTO owner;
    private List<PropertyImageDTO> images;
    private String primaryImageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PropertyImageDTO {
        private Long id;
        private String imageUrl;
        private Boolean isPrimary;
        private Integer displayOrder;
    }
}

class PropertyRequest {
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreatePropertyRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Description is required")
        private String description;

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        private BigDecimal price;

        @NotBlank(message = "Address is required")
        private String addressLine;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        @NotBlank(message = "ZIP code is required")
        private String zipCode;

        @NotBlank
        private String country;

        private Double latitude;
        private Double longitude;

        @NotNull(message = "Property type is required")
        private PropertyType propertyType;

        @NotNull(message = "Listing type is required")
        private ListingType listingType;

        @Min(0) private Integer bedrooms;
        @Min(0) private Integer bathrooms;
        @Min(0) private Integer parkingSpaces;
        private BigDecimal areaSize;
        private Boolean isFurnished;
        private Boolean hasGarden;
        private Boolean hasPool;
        private Boolean hasGym;
        private Boolean hasSecurity;
        private Integer yearBuilt;
    }
}
