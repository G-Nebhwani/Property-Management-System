package com.pms.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pms.dto.ApiResponse;
import com.pms.entity.Notification;
import com.pms.entity.Property;
import com.pms.entity.User;
import com.pms.enums.Role;
import com.pms.exception.ResourceNotFoundException;
import com.pms.repository.NotificationRepository;
import com.pms.repository.UserRepository;
import com.pms.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

	private final NotificationRepository notificationRepository;
	private final UserRepository userRepository;

	@Override
	public void createNotification(Long userId, String title, String message, String type, String actionUrl) {

		User user = userRepository.findById(userId).orElse(null);

		if (user == null) {
			return;
		}

		Notification notification = Notification.builder().title(title).message(message).type(type).actionUrl(actionUrl)
				.user(user).isRead(false).build();

		notificationRepository.save(notification);
	}

	@Override
	public void notifyAdminsNewPropertyPendingApproval(Property property) {

		userRepository.findByRole(Role.ADMIN)
				.forEach(admin -> createNotification(
						admin.getId(), "New Property Pending Approval", "Property '" + property.getTitle() + "' by "
								+ property.getOwner().getFullName() + " needs approval.",
						"PROPERTY", "/admin/properties/" + property.getId()));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse.PagedResponse<?> getUserNotifications(Long userId, int page, int size) {

		Page<Notification> notifications = notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId,
				PageRequest.of(page, size));

		Page<Map<String, Object>> mappedNotifications = notifications.map(notification -> {

			Map<String, Object> data = new HashMap<>();

			data.put("id", notification.getId());
			data.put("title", notification.getTitle());
			data.put("message", notification.getMessage());
			data.put("type", notification.getType());
			data.put("isRead", notification.getIsRead());
			data.put("actionUrl", notification.getActionUrl());
			data.put("createdAt", notification.getCreatedAt());

			return data;
		});

		return ApiResponse.PagedResponse.from(mappedNotifications);
	}

	@Override
	@Transactional(readOnly = true)
	public Long getUnreadCount(Long userId) {

		return notificationRepository.countByUser_IdAndIsReadFalse(userId);
	}

	@Override
	public void markAllAsRead(Long userId) {

		notificationRepository.markAllAsReadByUserId(userId);
	}

	@Override
	public void markAsRead(Long notificationId, Long userId) {

		Notification notification = notificationRepository.findById(notificationId)
				.orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

		if (notification.getUser().getId().equals(userId)) {

			notification.setIsRead(true);

			notificationRepository.save(notification);
		}
	}
}