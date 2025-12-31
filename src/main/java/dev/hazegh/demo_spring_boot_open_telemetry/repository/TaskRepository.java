package dev.hazegh.demo_spring_boot_open_telemetry.repository;

import dev.hazegh.demo_spring_boot_open_telemetry.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    /**
     * Find tasks by status.
     * OpenTelemetry will automatically instrument this query.
     */
    List<Task> findByStatus(Task.TaskStatus status);
    
    /**
     * Find tasks by title containing a keyword (case-insensitive).
     * Demonstrates custom query auto-instrumentation.
     */
    List<Task> findByTitleContainingIgnoreCase(String keyword);
}

