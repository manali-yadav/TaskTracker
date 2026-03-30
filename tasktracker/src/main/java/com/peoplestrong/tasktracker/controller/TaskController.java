package com.peoplestrong.tasktracker.controller;

import com.peoplestrong.tasktracker.dto.TaskRequest;
import com.peoplestrong.tasktracker.dto.TaskResponse;
import com.peoplestrong.tasktracker.entity.Task;
import com.peoplestrong.tasktracker.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// Request response logging
// add error response handiling
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor

public class TaskController {

    private final TaskService taskService;

    // Get all employees — Admin only
    @GetMapping("/employees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<java.util.Map<String, Object>>> getAllEmployees() {
        return ResponseEntity.ok(taskService.getAllEmployees());
    }

    // Create task — Admin only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.createTask(request));
    }

    // Get all tasks created by admin
    @GetMapping("/created")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TaskResponse>> getMyCreatedTasks() {
        return ResponseEntity.ok(taskService.getMyCreatedTasks());
    }

    // Get all tasks assigned to logged in user
    @GetMapping("/assigned")
    public ResponseEntity<List<TaskResponse>> getMyAssignedTasks() {
        return ResponseEntity.ok(taskService.getMyAssignedTasks());
    }

    // Update task — Admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    // Update task status — Admin + Employee
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam Task.Status status) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
    }

    // Delete task — Admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.deleteTask(id));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<java.util.Map<String, Object>> getDashboard(){
        return ResponseEntity.ok(taskService.getDashboard());
    }

    // Get task history
    @GetMapping("/{id}/history")
    public ResponseEntity<TaskResponse> getTaskHistory(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskHistory(id));
    }
}