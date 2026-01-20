package com.taskflow.user.service;

import com.taskflow.user.api.dto.UserRequest;
import com.taskflow.user.api.dto.UserResponse;
import com.taskflow.user.domain.UserProfile;
import com.taskflow.user.api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getUser(Long id) {
        UserProfile profile = findById(id);
        return mapToResponse(profile);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        UserProfile profile = findById(id);
        
        profile.setEmail(request.getEmail());
        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setBio(request.getBio());

        UserProfile savedProfile = userRepository.save(profile);
        return mapToResponse(savedProfile);
    }
    
    // Helper to create a user if not exists (internal usage potentially) or simplified create logic
    @Transactional
    public UserResponse createUser(UserRequest request) {
        UserProfile profile = UserProfile.builder()
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .bio(request.getBio())
                .build();
        UserProfile saved = userRepository.save(profile);
        return mapToResponse(saved);
    }

    private UserProfile findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private UserResponse mapToResponse(UserProfile profile) {
        return UserResponse.builder()
                .id(profile.getId())
                .email(profile.getEmail())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .bio(profile.getBio())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
