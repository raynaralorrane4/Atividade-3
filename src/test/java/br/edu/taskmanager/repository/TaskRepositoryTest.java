package br.edu.taskmanager.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.taskmanager.entity.Task;
import br.edu.taskmanager.entity.TaskPriority;
import br.edu.taskmanager.entity.TaskStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class TaskRepositoryTest {
    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.saveAll(List.of(
                new Task("GitHub Copilot basics", null, TaskStatus.PENDING, TaskPriority.LOW),
                new Task("COPILOT in practice", null, TaskStatus.DONE, TaskPriority.HIGH),
                new Task("Spring Boot", null, TaskStatus.PENDING, TaskPriority.MEDIUM)));
    }

    @Test
    void shouldFindTitleIgnoringCase() {
        var result = repository.findByTitleContainingIgnoreCase("copilot");

        assertEquals(2, result.size());
    }

    @Test
    void shouldFindTasksByStatus() {
        var result = repository.findByStatus(TaskStatus.PENDING);

        assertEquals(2, result.size());
    }

    @Test
    void shouldFindTasksByTitleAndStatus() {
        var result = repository.findByTitleContainingIgnoreCaseAndStatus("copilot", TaskStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals("GitHub Copilot basics", result.get(0).getTitle());
    }
}
