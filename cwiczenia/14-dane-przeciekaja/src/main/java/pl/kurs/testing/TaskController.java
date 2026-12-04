package pl.kurs.testing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    public record TaskRequest(@NotBlank String title) {
    }

    public record TaskResponse(Long id, String title, boolean done) {
        static TaskResponse of(Task task) {
            return new TaskResponse(task.getId(), task.getTitle(), task.isDone());
        }
    }

    private final TaskRepository tasks;

    public TaskController(TaskRepository tasks) {
        this.tasks = tasks;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskRequest request) {
        return TaskResponse.of(tasks.save(new Task(request.title())));
    }

    @GetMapping
    public List<TaskResponse> all() {
        return tasks.findAll().stream().map(TaskResponse::of).toList();
    }

    @PostMapping("/{id}/done")
    @Transactional
    public TaskResponse markDone(@PathVariable long id) {
        Task task = tasks.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        task.setDone(true);
        return TaskResponse.of(task);
    }

    /** {"done": 2, "open": 5} */
    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return Map.of("done", tasks.countByDone(true), "open", tasks.countByDone(false));
    }
}
