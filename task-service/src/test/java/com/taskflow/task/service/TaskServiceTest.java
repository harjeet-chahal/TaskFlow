package com.taskflow.task.service;

import com.taskflow.task.api.dto.TaskRequest;
import com.taskflow.task.api.dto.TaskResponse;
import com.taskflow.task.api.exception.UnauthorizedAccessException;
import com.taskflow.task.domain.Task;
import com.taskflow.task.domain.TaskStatus;
import com.taskflow.task.infrastructure.TaskRepository;
import com.taskflow.task.service.mapper.TaskMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTask_ShouldReturnTaskResponse() {
        TaskRequest request = TaskRequest.builder()
                .title("Test Task")
                .userId(1L)
                .build();
        Task task = Task.builder().id(1L).title("Test Task").userId(1L).status(TaskStatus.CREATED).build();
        TaskResponse expectedResponse = TaskResponse.builder().id(1L).title("Test Task").status(TaskStatus.CREATED).build();

        when(taskMapper.toEntity(request)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(expectedResponse);

        TaskResponse actualResponse = taskService.createTask(request);

        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getId()).isEqualTo(1L);
        verify(taskRepository).save(task);
    }

    @Test
    void updateTaskStatus_ShouldUpdate_WhenUserIsOwner() {
        Long taskId = 1L;
        Long userId = 100L;
        Task task = Task.builder().id(taskId).userId(userId).status(TaskStatus.CREATED).build();
        Task updatedTask = Task.builder().id(taskId).userId(userId).status(TaskStatus.IN_PROGRESS).build();
        TaskResponse response = TaskResponse.builder().id(taskId).status(TaskStatus.IN_PROGRESS).build();

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);
        when(taskMapper.toResponse(updatedTask)).thenReturn(response);

        TaskResponse actual = taskService.updateTaskStatus(taskId, TaskStatus.IN_PROGRESS, userId);

        assertThat(actual.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void updateTaskStatus_ShouldThrowException_WhenUserIsNotOwner() {
        Long taskId = 1L;
        Long ownerId = 100L;
        Long otherUserId = 999L;
        Task task = Task.builder().id(taskId).userId(ownerId).status(TaskStatus.CREATED).build();

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.updateTaskStatus(taskId, TaskStatus.DONE, otherUserId))
                .isInstanceOf(UnauthorizedAccessException.class)
                .hasMessageContaining("Access Denied");
    }
}
