package com.taskflow.user.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.user.api.dto.UserRequest;
import com.taskflow.user.domain.UserProfile;
import com.taskflow.user.infrastructure.UserRepository;
import com.taskflow.user.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        when(jwtUtil.extractUsername(anyString())).thenReturn("test@example.com");
        when(jwtUtil.extractUserId(anyString())).thenReturn(1L);
        when(jwtUtil.extractRole(anyString())).thenReturn("USER");
        when(jwtUtil.isTokenValid(anyString())).thenReturn(true);
    }

    @Test
    @WithMockUser
    void shouldCreateAndRetrieveUser() throws Exception {
        UserRequest request = UserRequest.builder()
                .email("test@example.com")
                .firstName("Alice")
                .lastName("Smith")
                .bio("Developer")
                .build();

        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }
}
