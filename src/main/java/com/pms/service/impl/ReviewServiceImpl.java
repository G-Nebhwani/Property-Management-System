package com.pms.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pms.dto.ApiResponse;
import com.pms.dto.ReviewDTO;
import com.pms.dto.UserDTO;
import com.pms.entity.Property;
import com.pms.entity.Review;
import com.pms.entity.User;
import com.pms.exception.BadRequestException;
import com.pms.exception.ResourceNotFoundException;
import com.pms.exception.UnauthorizedException;
import com.pms.repository.PropertyRepository;
import com.pms.repository.ReviewRepository;
import com.pms.repository.UserRepository;
import com.pms.service.ReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

	private final ReviewRepository reviewRepository;
	private final PropertyRepository propertyRepository;
	private final UserRepository userRepository;

	@Override
	public ReviewDTO addReview(ReviewDTO.CreateReviewRequest request, Long userId) {
		if (reviewRepository.findByPropertyIdAndUserId(request.getPropertyId(), userId).isPresent()) {
			throw new BadRequestException("You have already reviewed this property");
		}

		Property property = propertyRepository.findById(request.getPropertyId())
				.orElseThrow(() -> new ResourceNotFoundException("Property not found"));
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		Review review = Review.builder().rating(request.getRating()).comment(request.getComment()).property(property)
				.user(user).build();
		Review saved = reviewRepository.save(review);

		// Update property rating
		Double avg = reviewRepository.getAverageRatingByPropertyId(property.getId());
		Integer count = reviewRepository.countByPropertyId(property.getId());
		property.setAverageRating(avg);
		property.setTotalReviews(count);
		propertyRepository.save(property);

		return mapToDTO(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse.PagedResponse<ReviewDTO> getPropertyReviews(Long propertyId, Pageable pageable) {
		Page<Review> reviews = reviewRepository.findByPropertyId(propertyId, pageable);
		return ApiResponse.PagedResponse.from(reviews.map(this::mapToDTO));
	}

	@Override
	public void deleteReview(Long reviewId, Long userId) {
		Review review = reviewRepository.findById(reviewId)
				.orElseThrow(() -> new ResourceNotFoundException("Review not found"));
		if (!review.getUser().getId().equals(userId)) {
			throw new UnauthorizedException("Not authorized to delete this review");
		}
		reviewRepository.delete(review);
	}

	private ReviewDTO mapToDTO(Review r) {
		UserDTO uDto = new UserDTO();
		uDto.setId(r.getUser().getId());
		uDto.setFullName(r.getUser().getFullName());
		uDto.setProfileImage(r.getUser().getProfileImage());

		return ReviewDTO.builder().id(r.getId()).rating(r.getRating()).comment(r.getComment()).user(uDto)
				.propertyId(r.getProperty().getId()).createdAt(r.getCreatedAt()).build();
	}
}
