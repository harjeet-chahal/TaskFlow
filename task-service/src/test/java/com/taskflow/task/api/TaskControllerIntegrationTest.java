package com.taskflow.task.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.task.api.dto.TaskRequest;
import com.taskflow.task.domain.Task;
import com.taskflow.task.domain.TaskStatus;
import com.taskflow.task.infrastructure.TaskRepository;
import com.taskflow.task.security.JwtUtil;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @MockBean
    private JwtUtil jwtUtil; // Mock JwtUtil to bypass token validation logic if filter uses it

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        // Mock JwtUtil behavior for filter
        when(jwtUtil.extractUsername(anyString())).thenReturn("test@example.com");
        when(jwtUtil.extractUserId(anyString())).thenReturn(1L);
        when(jwtUtil.extractRole(anyString())).thenReturn("USER");
        when(jwtUtil.isTokenValid(anyString())).thenReturn(true);
    }

    @Test
    @WithMockUser // Spring Security Mock User
    void shouldCreateTask() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Integration Task")
                .userId(1L)
                .build();

        mockMvc.perform(post("/api/v1/tasks")
                        .header("Authorization", "Bearer valid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Task"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    @WithMockUser
    void shouldGetTasksByUserId() throws Exception {
        Task task = Task.builder().title("My Task").userId(1L).status(TaskStatus.CREATED).build();
        taskRepository.save(task);

        mockMvc.perform(get("/api/v1/tasks/user/1")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("My Task"));
    }
}
