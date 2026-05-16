package com.pms.service;

import com.pms.dto.AuthDTOs;
import com.pms.dto.UserDTO;

public interface AuthService {
    AuthDTOs.AuthResponse register(AuthDTOs.RegisterRequest request);
    AuthDTOs.AuthResponse login(AuthDTOs.LoginRequest request);
    void forgotPassword(String email);
    void resetPassword(AuthDTOs.ResetPasswordRequest request);
    void changePassword(Long userId, AuthDTOs.ChangePasswordRequest request);
    UserDTO getCurrentUser(String email);
    UserDTO updateProfile(Long userId, UserDTO userDTO);
}
