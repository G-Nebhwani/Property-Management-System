package com.pms.service;

import org.springframework.data.domain.Pageable;

import com.pms.dto.ApiResponse;
import com.pms.dto.DashboardDTO;
import com.pms.dto.UserDTO;

public interface AdminService {
    DashboardDTO getDashboard();
    ApiResponse.PagedResponse<UserDTO> getAllUsers(Pageable pageable);
    UserDTO toggleUserStatus(Long userId);
    void deleteUser(Long userId);
}
