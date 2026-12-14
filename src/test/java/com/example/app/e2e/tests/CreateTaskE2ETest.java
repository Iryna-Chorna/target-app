package com.example.app.e2e.tests;

import com.example.app.e2e.base.BaseE2ETest;
import com.example.app.e2e.client.TaskApi;
import com.example.app.e2e.pages.TaskListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreateTaskE2ETest extends BaseE2ETest {

    private static final String DUPLICATE_TITLE_ERROR = "A task with this title already exists.";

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
    @DisplayName("F-02: duplicate title shows an in-line error and sends no request")
    void rejectsDuplicateTitle() {
        String title = uniqueTitle("Learn Selenide");
        TaskApi.createTask(title);

        new TaskListPage()
                .open()
                .trackCreateRequests()
                .addTask(title)
                .shouldShowError(DUPLICATE_TITLE_ERROR)
                .shouldHaveSingleTask(title)
                .shouldNotHaveSentCreateRequest();
    }

    @Test
    @DisplayName("F-02: duplicate title in a different case shows an in-line error and sends no request")
    void rejectsDuplicateTitleIgnoringCase() {
        String title = uniqueTitle("Learn Selenide");
        String upperCaseTitle = title.toUpperCase();
        TaskApi.createTask(title);

        new TaskListPage()
                .open()
                .trackCreateRequests()
                .addTask(upperCaseTitle)
                .shouldShowError(DUPLICATE_TITLE_ERROR)
                .shouldHaveSingleTask(title)
                .shouldNotHaveSentCreateRequest();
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
