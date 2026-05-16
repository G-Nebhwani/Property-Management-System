package com.pms.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pms.dto.ApiResponse;
import com.pms.entity.User;
import com.pms.repository.UserRepository;
import com.pms.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

	private final NotificationService notificationService;
	private final UserRepository userRepository;

	@GetMapping
	public ResponseEntity<ApiResponse<?>> getNotifications(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal UserDetails userDetails) {

		User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

		return ResponseEntity
				.ok(ApiResponse.success(notificationService.getUserNotifications(user.getId(), page, size)));
	}

	@GetMapping("/unread-count")
	public ResponseEntity<ApiResponse<Long>> getUnreadCount(@AuthenticationPrincipal UserDetails userDetails) {

		User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

		return ResponseEntity.ok(ApiResponse.success(notificationService.getUnreadCount(user.getId())));
	}

	@PatchMapping("/mark-all-read")
	public ResponseEntity<ApiResponse<Void>> markAllAsRead(@AuthenticationPrincipal UserDetails userDetails) {

		User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

		notificationService.markAllAsRead(user.getId());

		return ResponseEntity.ok(ApiResponse.success(null, "All notifications marked as read"));
	}

	@PatchMapping("/{id}/read")
	public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails) {

		User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

		notificationService.markAsRead(id, user.getId());

		return ResponseEntity.ok(ApiResponse.success(null, "Notification marked as read"));
	}
}