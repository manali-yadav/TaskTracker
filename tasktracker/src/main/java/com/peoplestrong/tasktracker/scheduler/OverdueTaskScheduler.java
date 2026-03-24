package com.peoplestrong.tasktracker.scheduler;

import com.peoplestrong.tasktracker.entity.Task;
import com.peoplestrong.tasktracker.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class OverdueTaskScheduler {

    private final TaskRepository taskRepository;

    // Runs every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void markOverdueTasks() {

        log.info("Scheduler running — checking overdue tasks...");

        List<Task> overdueTasks = taskRepository
                .findByDueDateBeforeAndIsOverdueFalseAndStatusNot(
                        LocalDate.now(),
                        Task.Status.DONE
                );

        if (overdueTasks.isEmpty()) {
            log.info("No overdue tasks found.");
            return;
        }

        overdueTasks.forEach(task -> task.setIsOverdue(true));
        taskRepository.saveAll(overdueTasks);

        log.info("Marked {} tasks as overdue.", overdueTasks.size());
    }
}