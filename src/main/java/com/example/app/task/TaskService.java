package com.example.app.task;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task create(String title) {
        return repository.save(new Task(title));
    }

    public Task updateDone(Long id, boolean done) {
        Task task = repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        task.setDone(done);
        return repository.save(task);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
