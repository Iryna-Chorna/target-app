package com.example.app.e2e.tests;

import com.example.app.e2e.base.BaseE2ETest;
import com.example.app.e2e.client.TaskApi;
import com.example.app.e2e.pages.TaskListPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated
class TaskListE2ETest extends BaseE2ETest {

    @BeforeEach
    void deleteAllTasks() {
        TaskApi.deleteAllTasks();
    }

    @Test
    @DisplayName("F-01: page shows all existing tasks")
    void showsAllExistingTasks() {
        String firstTitle = uniqueTitle("Buy milk");
        String secondTitle = uniqueTitle("Walk the dog");
        TaskApi.createTask(firstTitle);
        TaskApi.createTask(secondTitle);

        new TaskListPage()
                .open()
                .shouldHaveExactlyTasks(firstTitle, secondTitle);
    }

    @Test
    @DisplayName("F-01: page shows \"No tasks yet.\" when the list is empty")
    void showsEmptyMessageWhenNoTasks() {
        new TaskListPage()
                .open()
                .shouldShowEmptyMessage("No tasks yet.")
                .shouldHaveNoTasks();
    }
}
