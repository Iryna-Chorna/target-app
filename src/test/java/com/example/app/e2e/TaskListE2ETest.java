package com.example.app.e2e;

import com.example.app.e2e.pages.TaskListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * F-01 View task list.
 * Precondition: the app is running at app.url (local.properties) with no tasks,
 * e.g. freshly started (data is in-memory H2 and lost on restart).
 */
class TaskListE2ETest extends BaseE2ETest {

    @Test
    @DisplayName("F-01: page shows \"No tasks yet.\" when the list is empty")
    void showsEmptyMessageWhenNoTasks() {
        new TaskListPage()
                .open()
                .shouldShowEmptyMessage("No tasks yet.")
                .shouldHaveNoTasks();
    }
}
