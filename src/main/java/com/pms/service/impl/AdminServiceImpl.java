package com.pms.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pms.dto.ApiResponse;
import com.pms.dto.DashboardDTO;
import com.pms.dto.UserDTO;
import com.pms.entity.User;
import com.pms.enums.BookingStatus;
import com.pms.enums.PropertyStatus;
import com.pms.enums.Role;
import com.pms.exception.ResourceNotFoundException;
import com.pms.repository.BookingRepository;
import com.pms.repository.PaymentRepository;
import com.pms.repository.PropertyRepository;
import com.pms.repository.UserRepository;
import com.pms.service.AdminService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardDTO getDashboard() {
        return DashboardDTO.builder()
                .totalUsers(userRepository.count())
                .totalOwners(userRepository.countByRole(Role.OWNER))
                .totalCustomers(userRepository.countByRole(Role.CUSTOMER))
                .totalProperties(propertyRepository.count())
                .availableProperties(propertyRepository.countByStatus(PropertyStatus.AVAILABLE))
                .pendingApprovalProperties(propertyRepository.countByStatus(PropertyStatus.PENDING_APPROVAL))
                .totalBookings(bookingRepository.count())
                .pendingBookings(bookingRepository.countByStatus(BookingStatus.PENDING))
                .confirmedBookings(bookingRepository.countByStatus(BookingStatus.CONFIRMED))
                .totalPayments(paymentRepository.count())
                .totalRevenue(paymentRepository.getTotalRevenue())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse.PagedResponse<UserDTO> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return ApiResponse.PagedResponse.from(users.map(this::mapToUserDTO));
    }

    @Override
    public UserDTO toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(!user.getIsActive());
        return mapToUserDTO(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }

    private UserDTO mapToUserDTO(User u) {
        return UserDTO.builder()
                .id(u.getId()).firstName(u.getFirstName()).lastName(u.getLastName())
                .fullName(u.getFullName()).email(u.getEmail()).phone(u.getPhone())
                .role(u.getRole()).isActive(u.getIsActive()).createdAt(u.getCreatedAt())
                .build();
    }
}
