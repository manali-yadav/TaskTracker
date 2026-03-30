package com.peoplestrong.tasktracker.service;

import com.peoplestrong.tasktracker.dto.TaskRequest;
import com.peoplestrong.tasktracker.dto.TaskResponse;
import com.peoplestrong.tasktracker.entity.Task;
import com.peoplestrong.tasktracker.entity.User;
import com.peoplestrong.tasktracker.repository.TaskRepository;
import com.peoplestrong.tasktracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        try {
            String email = SecurityContextHolder.getContext()
                    .getAuthentication().getName();
            return userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new RuntimeException("User not found!"));
        } catch (RuntimeException ex) {
            log.error("Failed to get current user: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error getting current user: {}",
                    ex.getMessage());
            throw new RuntimeException("Authentication error!");
        }
    }

    private TaskResponse mapToResponse(Task task) {
        try {
            TaskResponse response = new TaskResponse();
            response.setId(task.getId());
            response.setTitle(task.getTitle());
            response.setDescription(task.getDescription());
            response.setStatus(task.getStatus());
            response.setPriority(task.getPriority());
            response.setDueDate(task.getDueDate());
            response.setIsOverdue(task.getIsOverdue());
            response.setCreatedByName(task.getCreatedBy().getName());
            response.setAssignedToName(task.getAssignedTo().getName());
            response.setAssignedToEmail(task.getAssignedTo().getEmail());
            response.setCreatedAt(task.getCreatedAt());
            response.setStartedAt(task.getStartedAt());
            response.setCompletedAt(task.getCompletedAt());
            return response;
        } catch (Exception ex) {
            log.error("Error mapping task to response: {}", ex.getMessage());
            throw new RuntimeException("Error processing task data!");
        }
    }

    public TaskResponse createTask(TaskRequest request) {
        try {
            log.info("Creating task: {}", request.getTitle());

            User admin = getCurrentUser();

            User assignedTo;
            if (request.getAssignedTo() == 0) {
                assignedTo = admin;
            } else {
                assignedTo = userRepository
                        .findById(request.getAssignedTo())
                        .orElseThrow(() -> new RuntimeException(
                                "Assigned user not found!"));
            }

            Task task = new Task();
            task.setTitle(request.getTitle());
            task.setDescription(request.getDescription());
            task.setPriority(request.getPriority());
            task.setDueDate(request.getDueDate());
            task.setStatus(Task.Status.OPEN);
            task.setCreatedBy(admin);
            task.setAssignedTo(assignedTo);

            TaskResponse response = mapToResponse(taskRepository.save(task));
            log.info("Task created successfully with id: {}", response.getId());
            return response;

        } catch (RuntimeException ex) {
            log.error("Failed to create task: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error creating task: {}", ex.getMessage());
            throw new RuntimeException("Failed to create task!");
        }
    }

    public List<TaskResponse> getMyCreatedTasks() {
        try {
            User admin = getCurrentUser();
            log.debug("Fetching tasks created by: {}", admin.getEmail());
            return taskRepository.findByCreatedBy(admin)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } catch (RuntimeException ex) {
            log.error("Failed to get created tasks: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error fetching created tasks: {}",
                    ex.getMessage());
            throw new RuntimeException("Failed to fetch tasks!");
        }
    }

    public List<TaskResponse> getMyAssignedTasks() {
        try {
            User user = getCurrentUser();
            log.debug("Fetching tasks assigned to: {}", user.getEmail());
            return taskRepository.findByAssignedTo(user)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } catch (RuntimeException ex) {
            log.error("Failed to get assigned tasks: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error fetching assigned tasks: {}",
                    ex.getMessage());
            throw new RuntimeException("Failed to fetch tasks!");
        }
    }

    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        try {
            log.info("Updating task id: {}", taskId);

            Task task = taskRepository.findById(taskId)
                    .orElseThrow(() ->
                            new RuntimeException("Task not found!"));

            User assignedTo = userRepository
                    .findById(request.getAssignedTo())
                    .orElseThrow(() -> new RuntimeException(
                            "Assigned user not found!"));

            task.setTitle(request.getTitle());
            task.setDescription(request.getDescription());
            task.setPriority(request.getPriority());
            task.setDueDate(request.getDueDate());
            task.setAssignedTo(assignedTo);

            TaskResponse response = mapToResponse(taskRepository.save(task));
            log.info("Task updated successfully: {}", taskId);
            return response;

        } catch (RuntimeException ex) {
            log.error("Failed to update task {}: {}",
                    taskId, ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error updating task: {}", ex.getMessage());
            throw new RuntimeException("Failed to update task!");
        }
    }

    public TaskResponse updateTaskStatus(Long taskId, Task.Status newStatus) {
        try {
            log.info("Updating status of task {} to {}", taskId, newStatus);

            Task task = taskRepository.findById(taskId)
                    .orElseThrow(() ->
                            new RuntimeException("Task not found!"));

            task.setStatus(newStatus);

            if (newStatus == Task.Status.IN_PROGRESS
                    && task.getStartedAt() == null) {
                task.setStartedAt(LocalDateTime.now());
            }

            if (newStatus == Task.Status.DONE) {
                task.setCompletedAt(LocalDateTime.now());
                task.setIsOverdue(false);
                if (task.getStartedAt() == null) {
                    task.setStartedAt(LocalDateTime.now());
                }
            }

            if (newStatus != Task.Status.DONE) {
                task.setCompletedAt(null);
            }

            TaskResponse response = mapToResponse(taskRepository.save(task));
            log.info("Task status updated successfully: {}", taskId);
            return response;

        } catch (RuntimeException ex) {
            log.error("Failed to update task status {}: {}",
                    taskId, ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error updating task status: {}",
                    ex.getMessage());
            throw new RuntimeException("Failed to update task status!");
        }
    }

    public String deleteTask(Long taskId) {
        try {
            log.info("Deleting task id: {}", taskId);

            Task task = taskRepository.findById(taskId)
                    .orElseThrow(() ->
                            new RuntimeException("Task not found!"));

            taskRepository.delete(task);
            log.info("Task deleted successfully: {}", taskId);
            return "Task deleted successfully!";

        } catch (RuntimeException ex) {
            log.error("Failed to delete task {}: {}",
                    taskId, ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error deleting task: {}", ex.getMessage());
            throw new RuntimeException("Failed to delete task!");
        }
    }

    public Map<String, Object> getDashboard() {
        try {
            User user = getCurrentUser();
            log.debug("Loading dashboard for: {}", user.getEmail());

            List<TaskResponse> myTasks = taskRepository
                    .findByAssignedTo(user)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());

            List<TaskResponse> overdueTasks = myTasks.stream()
                    .filter(task -> task.getIsOverdue()
                            && task.getStatus() != Task.Status.DONE)
                    .collect(Collectors.toList());

            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("myTasks", myTasks);
            dashboard.put("overdueTasks", overdueTasks);

            if (user.getRole() == User.Role.ADMIN) {
                List<TaskResponse> tasksICreated = taskRepository
                        .findByCreatedBy(user)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());
                dashboard.put("tasksICreated", tasksICreated);
            }

            log.debug("Dashboard loaded successfully for: {}",
                    user.getEmail());
            return dashboard;

        } catch (RuntimeException ex) {
            log.error("Failed to load dashboard: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error loading dashboard: {}",
                    ex.getMessage());
            throw new RuntimeException("Failed to load dashboard!");
        }
    }

    public List<Map<String, Object>> getAllEmployees() {
        try {
            log.debug("Fetching all employees");
            return userRepository.findAll()
                    .stream()
                    .filter(user -> user.getRole() == User.Role.EMPLOYEE)
                    .map(user -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", user.getId());
                        map.put("name", user.getName());
                        map.put("email", user.getEmail());
                        return map;
                    })
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            log.error("Failed to fetch employees: {}", ex.getMessage());
            throw new RuntimeException("Failed to fetch employees!");
        }
    }

    public TaskResponse getTaskHistory(Long taskId) {
        try {
            log.debug("Fetching history for task: {}", taskId);
            Task task = taskRepository.findById(taskId)
                    .orElseThrow(() ->
                            new RuntimeException("Task not found!"));
            return mapToResponse(task);
        } catch (RuntimeException ex) {
            log.error("Failed to get task history {}: {}",
                    taskId, ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error fetching task history: {}",
                    ex.getMessage());
            throw new RuntimeException("Failed to fetch task history!");
        }
    }
}