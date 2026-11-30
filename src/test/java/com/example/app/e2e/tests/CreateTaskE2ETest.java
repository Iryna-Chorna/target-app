package com.example.app.e2e.tests;

import com.example.app.e2e.base.BaseE2ETest;
import com.example.app.e2e.pages.TaskListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreateTaskE2ETest extends BaseE2ETest {

    @Test
    @DisplayName("F-02: valid title adds an unchecked task to the list")
    void addsUncheckedTask() {
        String title = uniqueTitle("Learn Selenide");

        new TaskListPage()
                .open()
                .addTask(title)
                .shouldHaveTasks(title)
                .shouldBeNotDone(title);
    }

    @Test
    @DisplayName("F-02: input field is cleared after a successful add")
    void clearsInputAfterAdd() {
        String title = uniqueTitle("Learn Selenide");

        new TaskListPage()
                .open()
                .addTask(title)
                .shouldHaveTasks(title)
                .shouldHaveEmptyTitleInput();
    }

    @Test
    @DisplayName("F-02: blank or whitespace-only title shows a validation message and adds nothing")
    void rejectsBlankTitle() {
        new TaskListPage()
                .open()
                .addTask("   ")
                .shouldShowError("Please enter a task title.")
                .shouldHaveNoBlankTasks();
    }

    @Test
    @DisplayName("F-02: failed create request shows \"Could not add task.\"")
    void showsErrorWhenCreateFails() {
        String title = uniqueTitle("Learn Selenide");

        new TaskListPage()
                .open()
                .simulateCreateFailure()
                .addTask(title)
                .shouldShowError("Could not add task.")
                .shouldNotHaveTask(title);
    }
}
