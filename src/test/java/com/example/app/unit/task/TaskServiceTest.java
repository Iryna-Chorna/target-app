package com.example.app.unit.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.app.task.Task;
import com.example.app.task.TaskNotFoundException;
import com.example.app.task.TaskRepository;
import com.example.app.task.TaskService;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class TaskServiceTest {

    @Test
    void createStoresNewTaskAsNotDone() {
        TaskRepository repo = mock(TaskRepository.class);
        when(repo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        TaskService service = new TaskService(repo);

        Task created = service.create("Write tests");

        assertThat(created.getTitle()).isEqualTo("Write tests");
        assertThat(created.isDone()).isFalse();
    }

    @Test
    void updateDoneChangesStatus() {
        TaskRepository repo = mock(TaskRepository.class);
        Task existing = new Task("Ship it");
        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        TaskService service = new TaskService(repo);

        Task updated = service.updateDone(1L, true);

        assertThat(updated.isDone()).isTrue();
    }

    @Test
    void updateDoneThrowsForUnknownId() {
        TaskRepository repo = mock(TaskRepository.class);
        when(repo.findById(99L)).thenReturn(Optional.empty());
        TaskService service = new TaskService(repo);

        assertThatThrownBy(() -> service.updateDone(99L, true))
                .isInstanceOf(TaskNotFoundException.class);
    }
}
