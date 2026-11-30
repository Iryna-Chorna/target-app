package com.example.app.e2e.tests;

import com.example.app.e2e.base.BaseE2ETest;
import com.example.app.e2e.client.TaskApi;
import com.example.app.e2e.pages.TaskListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DeleteTaskE2ETest extends BaseE2ETest {

    @Test
    @DisplayName("F-04: clicking Delete removes the task from the list")
    void removesTask() {
        String deletedTitle = uniqueTitle("Buy milk");
        String keptTitle = uniqueTitle("Walk the dog");
        TaskApi.createTask(deletedTitle);
        TaskApi.createTask(keptTitle);

        new TaskListPage()
                .open()
                .deleteTask(deletedTitle)
                .shouldNotHaveTask(deletedTitle)
                .shouldHaveTasks(keptTitle);
    }
}
