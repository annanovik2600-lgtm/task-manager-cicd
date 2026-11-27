package by.edu.example.taskmanager.web;
import by.edu.example.taskmanager.exception.TaskNotFoundException;
import by.edu.example.taskmanager.dto.*;
import by.edu.example.taskmanager.model.Task;
import by.edu.example.taskmanager.model.TaskPriority;
import by.edu.example.taskmanager.model.TaskStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final List<Task> tasks = new ArrayList<>();
    private long nextId = 1;

    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskPriority priority = request.priority() != null ? request.priority() : TaskPriority.NORMAL;
        // Добавили Instant.now() шестым аргументом
        Task task = new Task(nextId++, request.title(), request.description(), priority, TaskStatus.NEW, java.time.Instant.now());
        tasks.add(task);
        return ResponseEntity.created(java.net.URI.create("/api/tasks/" + task.id())).body(task);
    }


    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks(@RequestParam(required = false) String priority) {
        if (priority != null) {
            try {
                TaskPriority priorityEnum = TaskPriority.valueOf(priority);
                List<Task> filtered = tasks.stream()
                        .filter(t -> t.priority() == priorityEnum)
                        .collect(Collectors.toList());
                return ResponseEntity.ok(filtered);
            } catch (IllegalArgumentException e) {
                // Обработка ошибки для теста unknownPriorityInQueryReturnsBadRequestApiError
                throw new IllegalArgumentException("Invalid priority. Allowed values: LOW, NORMAL, HIGH");
            }
        }
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTask(@PathVariable long id) {
        for (Task t : tasks) {
            if (t.id() == id) {
                return ResponseEntity.ok(t);
            }
        }
        throw new TaskNotFoundException(id); // Передаем id, а не строку!
    }

    @PatchMapping("/{id}/priority")
    public ResponseEntity<Task> updatePriority(@PathVariable long id, @RequestBody UpdateTaskPriorityRequest request) {
        if (request.priority() == null) {
            throw new IllegalArgumentException("Priority cannot be null");
        }
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.id() == id) {
                // Берем createdAt из старой задачи: task.createdAt()
                Task updatedTask = new Task(task.id(), task.title(), task.description(), request.priority(), task.status(), task.createdAt());
                tasks.set(i, updatedTask);
                return ResponseEntity.ok(updatedTask);
            }
        }
        throw new TaskNotFoundException(id);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(@PathVariable long id, @RequestBody UpdateTaskStatusRequest request) {
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.id() == id) {
                // Берем createdAt из старой задачи: task.createdAt()
                Task updatedTask = new Task(task.id(), task.title(), task.description(), task.priority(), request.status(), task.createdAt());
                tasks.set(i, updatedTask);
                return ResponseEntity.ok(updatedTask);
            }
        }
        throw new TaskNotFoundException(id);
    }
}