package com.peoplestrong.tasktracker.service;

import com.peoplestrong.tasktracker.dto.TaskRequest;
import com.peoplestrong.tasktracker.dto.TaskResponse;
import com.peoplestrong.tasktracker.entity.Task;
import com.peoplestrong.tasktracker.entity.User;
import com.peoplestrong.tasktracker.repository.TaskRepository;
import com.peoplestrong.tasktracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // Get currently logged in user
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found!"));
    }

    // Convert Task entity to TaskResponse DTO
    private TaskResponse mapToResponse(Task task) {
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
        return response;
    }

    // Create task — Admin only
    public TaskResponse createTask(TaskRequest request) {
        User admin = getCurrentUser();

        User assignedTo;
        if (request.getAssignedTo() == 0) {
            assignedTo = admin;
        } else {
            assignedTo = userRepository.findById(request.getAssignedTo())
                    .orElseThrow(() -> new RuntimeException("Assigned user not found!"));
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setStatus(Task.Status.OPEN);
        task.setCreatedBy(admin);
        task.setAssignedTo(assignedTo);

        return mapToResponse(taskRepository.save(task));
    }

    // Get all tasks created by logged in admin
    public List<TaskResponse> getMyCreatedTasks() {
        User admin = getCurrentUser();
        return taskRepository.findByCreatedBy(admin)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get all tasks assigned to logged in user
    public List<TaskResponse> getMyAssignedTasks() {
        User user = getCurrentUser();
        return taskRepository.findByAssignedTo(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Update task — Admin only
    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found!"));

        User assignedTo = userRepository.findById(request.getAssignedTo())
                .orElseThrow(() -> new RuntimeException("Assigned user not found!"));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setAssignedTo(assignedTo);

        return mapToResponse(taskRepository.save(task));
    }

    // Update task status — Admin + Employee
    public TaskResponse updateTaskStatus(Long taskId, Task.Status newStatus) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found!"));

        task.setStatus(newStatus);

        // If task is done, mark as not overdue
        if (newStatus == Task.Status.DONE) {
            task.setIsOverdue(false);
        }

        return mapToResponse(taskRepository.save(task));
    }

    // Delete task — Admin only
    public String deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found!"));
        taskRepository.delete(task);
        return "Task deleted successfully!";
    }

    // Get overdue tasks for logged in user
    public List<TaskResponse> getOverdueTasks() {
        User user = getCurrentUser();
        return taskRepository.findByAssignedTo(user)
                .stream()
                .filter(task -> task.getIsOverdue()
                        && task.getStatus() != Task.Status.DONE)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get dashboard data for logged in user
    public java.util.Map<String, Object> getDashboard() {
        User user = getCurrentUser();

        List<TaskResponse> myTasks = getMyAssignedTasks();
        List<TaskResponse> overdueTasks = getOverdueTasks();

        // If admin — also get tasks they created
        List<TaskResponse> createdTasks = null;
        if (user.getRole() == User.Role.ADMIN) {
            createdTasks = getMyCreatedTasks();
        }

        java.util.Map<String, Object> dashboard = new java.util.HashMap<>();
        dashboard.put("myTasks", myTasks);
        dashboard.put("overdueTasks", overdueTasks);
        if (createdTasks != null) {
            dashboard.put("tasksICreated", createdTasks);
        }

        return dashboard;
    }

    // Get all employees
    public List<java.util.Map<String, Object>> getAllEmployees() {
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == User.Role.EMPLOYEE)
                .map(user -> {
                    java.util.Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", user.getId());
                    map.put("name", user.getName());
                    map.put("email", user.getEmail());
                    return map;
                })
                .collect(Collectors.toList());
    }
}