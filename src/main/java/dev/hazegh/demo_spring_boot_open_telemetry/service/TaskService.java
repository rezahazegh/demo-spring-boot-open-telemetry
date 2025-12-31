package dev.hazegh.demo_spring_boot_open_telemetry.service;

import dev.hazegh.demo_spring_boot_open_telemetry.model.Task;
import dev.hazegh.demo_spring_boot_open_telemetry.repository.TaskRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final Counter tasksCreatedCounter;
    private final Counter tasksCompletedCounter;
    private final Timer taskOperationTimer;

    public TaskService(TaskRepository taskRepository, MeterRegistry meterRegistry) {
        this.taskRepository = taskRepository;
        
        // Initialize custom metrics
        this.tasksCreatedCounter = Counter.builder("tasks.created")
                .description("Total number of tasks created")
                .tag("service", "task")
                .register(meterRegistry);
        
        this.tasksCompletedCounter = Counter.builder("tasks.completed")
                .description("Total number of tasks marked as done")
                .tag("service", "task")
                .register(meterRegistry);
        
        this.taskOperationTimer = Timer.builder("tasks.operation.duration")
                .description("Time taken for task operations")
                .tag("service", "task")
                .register(meterRegistry);
    }

    @WithSpan("TaskService.createTask")
    @Transactional
    public Task createTask(Task task) {
        return taskOperationTimer.record(() -> {
            logger.info("Creating new task: {}", task.getTitle());
            
            // Add custom span attributes
            Span currentSpan = Span.current();
            currentSpan.setAttribute("task.title", task.getTitle());
            currentSpan.setAttribute("task.status", task.getStatus().toString());
            
            try {
                Task savedTask = taskRepository.save(task);
                tasksCreatedCounter.increment();
                
                // Add span event
                currentSpan.addEvent("Task created successfully");
                logger.info("Task created with ID: {}", savedTask.getId());
                
                return savedTask;
            } catch (Exception e) {
                currentSpan.recordException(e);
                currentSpan.setStatus(StatusCode.ERROR, "Failed to create task");
                logger.error("Error creating task", e);
                throw e;
            }
        });
    }

    @WithSpan("TaskService.getAllTasks")
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        logger.info("Fetching all tasks");
        List<Task> tasks = taskRepository.findAll();
        
        Span currentSpan = Span.current();
        currentSpan.setAttribute("task.count", tasks.size());
        
        logger.info("Found {} tasks", tasks.size());
        return tasks;
    }

    @WithSpan("TaskService.getTaskById")
    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long id) {
        logger.info("Fetching task with ID: {}", id);
        
        Span currentSpan = Span.current();
        currentSpan.setAttribute("task.id", id);
        
        Optional<Task> task = taskRepository.findById(id);
        if (task.isPresent()) {
            currentSpan.addEvent("Task found");
            logger.info("Task found: {}", task.get().getTitle());
        } else {
            currentSpan.addEvent("Task not found");
            logger.warn("Task with ID {} not found", id);
        }
        
        return task;
    }

    @WithSpan("TaskService.updateTask")
    @Transactional
    public Optional<Task> updateTask(Long id, Task taskDetails) {
        return taskOperationTimer.record(() -> {
            logger.info("Updating task with ID: {}", id);
            
            Span currentSpan = Span.current();
            currentSpan.setAttribute("task.id", id);
            
            return taskRepository.findById(id).map(task -> {
                task.setTitle(taskDetails.getTitle());
                task.setDescription(taskDetails.getDescription());
                
                // Track status changes
                Task.TaskStatus oldStatus = task.getStatus();
                task.setStatus(taskDetails.getStatus());
                
                currentSpan.setAttribute("task.old_status", oldStatus.toString());
                currentSpan.setAttribute("task.new_status", taskDetails.getStatus().toString());
                
                Task updatedTask = taskRepository.save(task);
                
                // Increment counter if task is marked as done
                if (oldStatus != Task.TaskStatus.DONE && taskDetails.getStatus() == Task.TaskStatus.DONE) {
                    tasksCompletedCounter.increment();
                    currentSpan.addEvent("Task completed");
                }
                
                logger.info("Task {} updated successfully", id);
                return updatedTask;
            });
        });
    }

    @WithSpan("TaskService.deleteTask")
    @Transactional
    public boolean deleteTask(Long id) {
        logger.info("Deleting task with ID: {}", id);
        
        Span currentSpan = Span.current();
        currentSpan.setAttribute("task.id", id);
        
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            currentSpan.addEvent("Task deleted successfully");
            logger.info("Task {} deleted successfully", id);
            return true;
        } else {
            currentSpan.addEvent("Task not found for deletion");
            logger.warn("Task with ID {} not found for deletion", id);
            return false;
        }
    }

    @WithSpan("TaskService.getTasksByStatus")
    @Transactional(readOnly = true)
    public List<Task> getTasksByStatus(Task.TaskStatus status) {
        logger.info("Fetching tasks with status: {}", status);
        
        Span currentSpan = Span.current();
        currentSpan.setAttribute("task.status", status.toString());
        
        List<Task> tasks = taskRepository.findByStatus(status);
        currentSpan.setAttribute("task.count", tasks.size());
        
        logger.info("Found {} tasks with status {}", tasks.size(), status);
        return tasks;
    }

    @WithSpan("TaskService.searchTasks")
    @Transactional(readOnly = true)
    public List<Task> searchTasks(String keyword) {
        logger.info("Searching tasks with keyword: {}", keyword);
        
        Span currentSpan = Span.current();
        currentSpan.setAttribute("search.keyword", keyword);
        
        List<Task> tasks = taskRepository.findByTitleContainingIgnoreCase(keyword);
        currentSpan.setAttribute("task.count", tasks.size());
        
        logger.info("Found {} tasks matching keyword '{}'", tasks.size(), keyword);
        return tasks;
    }
}

