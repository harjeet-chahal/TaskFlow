package com.taskflow.task.service;

import com.taskflow.task.api.dto.TaskRequest;
import com.taskflow.task.api.dto.TaskResponse;
import com.taskflow.task.domain.Task;
import com.taskflow.task.domain.TaskStatus;
import com.taskflow.task.infrastructure.TaskRepository;
import com.taskflow.task.api.exception.ResourceNotFoundException;
import com.taskflow.task.api.exception.UnauthorizedAccessException;
import com.taskflow.task.service.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        Task task = taskMapper.toEntity(request);
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.CREATED);
        }
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponse(savedTask);
    }

    public TaskResponse getTask(Long id) {
        Task task = findTaskById(id);
        return taskMapper.toResponse(task);
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll().stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<TaskResponse> getTasksByUserId(Long userId) {
        return taskRepository.findByUserId(userId).stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTaskById(id);
        taskMapper.updateEntityFromRequest(request, task);
        return taskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long id, TaskStatus status, Long userId) {
        Task task = findTaskById(id);
        
        // Business Rule: Only owner can update status
        if (!task.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("Access Denied: Only the task owner can update the status.");
        }
        
        task.setStatus(status);
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponse(savedTask);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    private Task findTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }
}
