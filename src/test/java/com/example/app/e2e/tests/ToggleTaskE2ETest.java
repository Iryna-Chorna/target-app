package com.example.app.e2e.tests;

import com.example.app.e2e.base.BaseE2ETest;
import com.example.app.e2e.client.TaskApi;
import com.example.app.e2e.pages.TaskListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ToggleTaskE2ETest extends BaseE2ETest {

    @Test
    @DisplayName("F-03: ticking the checkbox shows the title with a strikethrough")
    void marksTaskDone() {
        String title = uniqueTitle("Buy milk");
        TaskApi.createTask(title);

        new TaskListPage()
                .open()
                .shouldBeNotDone(title)
                .markDone(title)
                .shouldBeDone(title);
    }

    @Test
    @DisplayName("F-03: unticking a done task removes the strikethrough")
    void marksTaskNotDone() {
        String title = uniqueTitle("Buy milk");
        long taskId = TaskApi.createTask(title);
        TaskApi.markTaskDone(taskId);

        new TaskListPage()
                .open()
                .shouldBeDone(title)
                .markNotDone(title)
                .shouldBeNotDone(title);
    }
}
