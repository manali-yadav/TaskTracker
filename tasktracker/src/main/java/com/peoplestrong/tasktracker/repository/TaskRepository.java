package com.peoplestrong.tasktracker.repository;

import com.peoplestrong.tasktracker.entity.Task;
import com.peoplestrong.tasktracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // All tasks assigned to a specific user
    List<Task> findByAssignedTo(User user);

    // All tasks created by a specific admin
    List<Task> findByCreatedBy(User user);

    // Admin's own tasks (created_by = assigned_to)
    List<Task> findByCreatedByAndAssignedTo(User createdBy, User assignedTo);

    // All tasks that are overdue and not yet marked
    List<Task> findByDueDateBeforeAndIsOverdueFalseAndStatusNot(
            LocalDate date, Task.Status status
    );
}