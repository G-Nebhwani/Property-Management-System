package com.pms.service;

import org.springframework.data.domain.Pageable;

import com.pms.dto.ApiResponse;
import com.pms.dto.ReviewDTO;

public interface ReviewService {
    ReviewDTO addReview(ReviewDTO.CreateReviewRequest request, Long userId);
    ApiResponse.PagedResponse<ReviewDTO> getPropertyReviews(Long propertyId, Pageable pageable);
    void deleteReview(Long reviewId, Long userId);
}
