package com.taskflow.user.service;

import com.taskflow.user.api.dto.UserResponse;
import com.taskflow.user.api.exception.ResourceNotFoundException;
import com.taskflow.user.domain.UserProfile;
import com.taskflow.user.infrastructure.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUser_ShouldReturnResponse_WhenFound() {
        UserProfile profile = UserProfile.builder().id(1L).email("test@example.com").firstName("John").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(profile));

        UserResponse response = userService.getUser(1L);

        assertThat(response.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void getUser_ShouldThrowException_WhenNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
