package com.pms.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pms.dto.ApiResponse;
import com.pms.dto.PropertyDTO;
import com.pms.entity.Property;
import com.pms.entity.PropertyImage;
import com.pms.entity.User;
import com.pms.enums.ListingType;
import com.pms.enums.PropertyStatus;
import com.pms.enums.PropertyType;
import com.pms.exception.ResourceNotFoundException;
import com.pms.exception.UnauthorizedException;
import com.pms.repository.PropertyRepository;
import com.pms.repository.UserRepository;
import com.pms.service.EmailService;
import com.pms.service.FileStorageService;
import com.pms.service.NotificationService;
import com.pms.service.PropertyService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PropertyServiceImpl implements PropertyService {

	private final PropertyRepository propertyRepository;
	private final UserRepository userRepository;
	private final FileStorageService fileStorageService;
	private final NotificationService notificationService;
	private final EmailService emailService;
	private final ModelMapper modelMapper;

	@Override
	public PropertyDTO createProperty(PropertyDTO.PropertyImageDTO imageDTO, Long ownerId) {
		User owner = userRepository.findById(ownerId)
				.orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

		// This is called from controller with a PropertyDTO - simplified here
		throw new UnsupportedOperationException("Use createPropertyFull method from controller");
	}

	public PropertyDTO createPropertyFull(PropertyDTO dto, Long ownerId) {
		User owner = userRepository.findById(ownerId)
				.orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

		Property property = Property.builder().title(dto.getTitle()).description(dto.getDescription())
				.price(dto.getPrice()).addressLine(dto.getAddressLine()).city(dto.getCity()).state(dto.getState())
				.zipCode(dto.getZipCode()).country(dto.getCountry() != null ? dto.getCountry() : "India")
				.latitude(dto.getLatitude()).longitude(dto.getLongitude()).propertyType(dto.getPropertyType())
				.listingType(dto.getListingType()).status(PropertyStatus.PENDING_APPROVAL).bedrooms(dto.getBedrooms())
				.bathrooms(dto.getBathrooms()).parkingSpaces(dto.getParkingSpaces()).areaSize(dto.getAreaSize())
				.isFurnished(dto.getIsFurnished() != null ? dto.getIsFurnished() : false)
				.hasGarden(dto.getHasGarden() != null ? dto.getHasGarden() : false)
				.hasPool(dto.getHasPool() != null ? dto.getHasPool() : false)
				.hasGym(dto.getHasGym() != null ? dto.getHasGym() : false)
				.hasSecurity(dto.getHasSecurity() != null ? dto.getHasSecurity() : false).yearBuilt(dto.getYearBuilt())
				.owner(owner).build();

		Property saved = propertyRepository.save(property);

		// Notify admins
		notificationService.notifyAdminsNewPropertyPendingApproval(saved);

		return mapToPropertyDTO(saved);
	}

	@Override
	@Transactional
	public PropertyDTO getPropertyById(Long id) {
		Property property = propertyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + id));

		propertyRepository.incrementViewCount(id);

		return mapToPropertyDTO(property);
	}

	@Override
	public PropertyDTO updateProperty(Long id, PropertyDTO dto, Long ownerId) {
		Property property = propertyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));

		if (!property.getOwner().getId().equals(ownerId)) {
			throw new UnauthorizedException("You don't have permission to edit this property");
		}

		property.setTitle(dto.getTitle());
		property.setDescription(dto.getDescription());
		property.setPrice(dto.getPrice());
		property.setAddressLine(dto.getAddressLine());
		property.setCity(dto.getCity());
		property.setState(dto.getState());
		property.setZipCode(dto.getZipCode());
		property.setLatitude(dto.getLatitude());
		property.setLongitude(dto.getLongitude());
		property.setPropertyType(dto.getPropertyType());
		property.setListingType(dto.getListingType());
		property.setBedrooms(dto.getBedrooms());
		property.setBathrooms(dto.getBathrooms());
		property.setParkingSpaces(dto.getParkingSpaces());
		property.setAreaSize(dto.getAreaSize());
		property.setIsFurnished(dto.getIsFurnished());
		property.setYearBuilt(dto.getYearBuilt());

		return mapToPropertyDTO(propertyRepository.save(property));
	}

	@Override
	public void deleteProperty(Long id, Long ownerId) {
		Property property = propertyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));

		if (!property.getOwner().getId().equals(ownerId)) {
			throw new UnauthorizedException("You don't have permission to delete this property");
		}

		// Delete associated images from storage
		property.getImages().forEach(img -> fileStorageService.deleteFile(img.getImageUrl()));
		propertyRepository.delete(property);
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse.PagedResponse<PropertyDTO> getAllProperties(int page, int size, String sortBy) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
		Page<Property> properties = propertyRepository.findByStatus(PropertyStatus.AVAILABLE, pageable);
		return ApiResponse.PagedResponse.from(properties.map(this::mapToPropertyDTO));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse.PagedResponse<PropertyDTO> getAllPropertiesForAdmin(PropertyStatus status, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<Property> properties = propertyRepository.findAllByOptionalStatus(status, pageable);
		return ApiResponse.PagedResponse.from(properties.map(this::mapToPropertyDTO));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse.PagedResponse<PropertyDTO> searchProperties(String city, PropertyType type,
			ListingType listingType, BigDecimal minPrice, BigDecimal maxPrice, Integer bedrooms, Boolean isFurnished,
			Pageable pageable) {
		Page<Property> result = propertyRepository.searchProperties(city, type, listingType, minPrice, maxPrice,
				bedrooms, isFurnished, pageable);
		return ApiResponse.PagedResponse.from(result.map(this::mapToPropertyDTO));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse.PagedResponse<PropertyDTO> getOwnerProperties(Long ownerId, Pageable pageable) {
		Page<Property> properties = propertyRepository.findByOwnerId(ownerId, pageable);
		return ApiResponse.PagedResponse.from(properties.map(this::mapToPropertyDTO));
	}

	@Override
	public PropertyDTO approveProperty(Long id) {
		Property property = propertyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));
		property.setStatus(PropertyStatus.AVAILABLE);
		Property saved = propertyRepository.save(property);

		// Notify owner
		notificationService.createNotification(property.getOwner().getId(), "Property Approved",
				"Your property '" + property.getTitle() + "' has been approved and is now live!", "PROPERTY",
				"/properties/" + property.getId());
		emailService.sendPropertyApprovedEmail(property.getOwner().getEmail(), property.getTitle());

		return mapToPropertyDTO(saved);
	}

	@Override
	public PropertyDTO rejectProperty(Long id, String reason) {
		Property property = propertyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));
		property.setStatus(PropertyStatus.REJECTED);
		Property saved = propertyRepository.save(property);

		notificationService.createNotification(property.getOwner().getId(), "Property Rejected",
				"Your property '" + property.getTitle() + "' was rejected. Reason: " + reason, "PROPERTY", null);

		return mapToPropertyDTO(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PropertyDTO> getNearbyProperties(Double lat, Double lng, Double radiusKm) {
		return propertyRepository.findNearbyProperties(lat, lng, radiusKm).stream().map(this::mapToPropertyDTO)
				.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public List<PropertyDTO> getFeaturedProperties() {
		return propertyRepository.findTop6ByStatusOrderByCreatedAtDesc(PropertyStatus.AVAILABLE).stream()
				.map(this::mapToPropertyDTO).collect(Collectors.toList());
	}

	@Override
	public void uploadImages(Long propertyId, List<MultipartFile> files, Long ownerId) {
		Property property = propertyRepository.findById(propertyId)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));

		if (!property.getOwner().getId().equals(ownerId)) {
			throw new UnauthorizedException("Not authorized");
		}

		boolean isFirst = property.getImages().isEmpty();
		for (int i = 0; i < files.size(); i++) {
			String url = fileStorageService.storeFile(files.get(i));
			PropertyImage image = PropertyImage.builder().imageUrl(url).imageName(files.get(i).getOriginalFilename())
					.isPrimary(isFirst && i == 0).displayOrder(property.getImages().size() + i).property(property)
					.build();
			property.getImages().add(image);
		}
		propertyRepository.save(property);
	}

	@Override
	public void deleteImage(Long propertyId, Long imageId, Long ownerId) {
		Property property = propertyRepository.findById(propertyId)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));

		if (!property.getOwner().getId().equals(ownerId)) {
			throw new UnauthorizedException("Not authorized");
		}

		property.getImages().removeIf(img -> {
			if (img.getId().equals(imageId)) {
				fileStorageService.deleteFile(img.getImageUrl());
				return true;
			}
			return false;
		});
		propertyRepository.save(property);
	}

	@Override
	public void addToFavorites(Long propertyId, Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		Property property = propertyRepository.findById(propertyId)
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));

		if (!user.getFavoriteProperties().contains(property)) {
			user.getFavoriteProperties().add(property);
			userRepository.save(user);
		}
	}

	@Override
	public void removeFromFavorites(Long propertyId, Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		user.getFavoriteProperties().removeIf(p -> p.getId().equals(propertyId));
		userRepository.save(user);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PropertyDTO> getFavoriteProperties(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return user.getFavoriteProperties().stream().map(this::mapToPropertyDTO).collect(Collectors.toList());
	}

	private PropertyDTO mapToPropertyDTO(Property property) {
		PropertyDTO dto = new PropertyDTO();
		dto.setId(property.getId());
		dto.setTitle(property.getTitle());
		dto.setDescription(property.getDescription());
		dto.setPrice(property.getPrice());
		dto.setAddressLine(property.getAddressLine());
		dto.setCity(property.getCity());
		dto.setState(property.getState());
		dto.setZipCode(property.getZipCode());
		dto.setCountry(property.getCountry());
		dto.setLatitude(property.getLatitude());
		dto.setLongitude(property.getLongitude());
		dto.setPropertyType(property.getPropertyType());
		dto.setListingType(property.getListingType());
		dto.setStatus(property.getStatus());
		dto.setBedrooms(property.getBedrooms());
		dto.setBathrooms(property.getBathrooms());
		dto.setParkingSpaces(property.getParkingSpaces());
		dto.setAreaSize(property.getAreaSize());
		dto.setIsFurnished(property.getIsFurnished());
		dto.setHasGarden(property.getHasGarden());
		dto.setHasPool(property.getHasPool());
		dto.setHasGym(property.getHasGym());
		dto.setHasSecurity(property.getHasSecurity());
		dto.setYearBuilt(property.getYearBuilt());
		dto.setAverageRating(property.getAverageRating());
		dto.setTotalReviews(property.getTotalReviews());
		dto.setViewCount(property.getViewCount());
		dto.setCreatedAt(property.getCreatedAt());
		dto.setUpdatedAt(property.getUpdatedAt());

		// Owner
		if (property.getOwner() != null) {
			com.pms.dto.UserDTO ownerDto = new com.pms.dto.UserDTO();
			ownerDto.setId(property.getOwner().getId());
			ownerDto.setFirstName(property.getOwner().getFirstName());
			ownerDto.setLastName(property.getOwner().getLastName());
			ownerDto.setFullName(property.getOwner().getFullName());
			ownerDto.setEmail(property.getOwner().getEmail());
			ownerDto.setPhone(property.getOwner().getPhone());
			ownerDto.setProfileImage(property.getOwner().getProfileImage());
			dto.setOwner(ownerDto);
		}

		// Images
		List<PropertyDTO.PropertyImageDTO> images = property.getImages().stream()
				.map(img -> new PropertyDTO.PropertyImageDTO(img.getId(), img.getImageUrl(), img.getIsPrimary(),
						img.getDisplayOrder()))
				.collect(Collectors.toList());
		dto.setImages(images);

		// Primary image
		images.stream().filter(img -> Boolean.TRUE.equals(img.getIsPrimary())).findFirst()
				.ifPresent(img -> dto.setPrimaryImageUrl(img.getImageUrl()));

		return dto;
	}
}
