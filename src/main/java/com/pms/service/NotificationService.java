package com.pms.service;

import com.pms.dto.ApiResponse;
import com.pms.entity.Property;

public interface NotificationService {

	void createNotification(Long userId, String title, String message, String type, String actionUrl);

	void notifyAdminsNewPropertyPendingApproval(Property property);

	ApiResponse.PagedResponse<?> getUserNotifications(Long userId, int page, int size);

	Long getUnreadCount(Long userId);

	void markAllAsRead(Long userId);

	void markAsRead(Long notificationId, Long userId);
}