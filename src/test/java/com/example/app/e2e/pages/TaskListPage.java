package com.example.app.e2e.pages;

import static com.codeborne.selenide.Condition.cssValue;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static org.assertj.core.api.Assertions.assertThat;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import java.util.Arrays;

public class TaskListPage {

    private static final String TASK_ITEM_LOCATOR = "[data-testid='task-item']";
    private static final String TASK_TITLE_LOCATOR = "[data-testid='task-title']";
    private static final String TASK_DONE_CHECKBOX_LOCATOR = "[data-testid='task-done']";
    private static final String TASK_DELETE_BUTTON_LOCATOR = "[data-testid='task-delete']";
    private final SelenideElement taskList = $("[data-testid='task-list']");
    private final SelenideElement emptyMessage = $("[data-testid='empty-message']");
    private final SelenideElement titleInput = $("[data-testid='new-task-title']");
    private final SelenideElement addButton = $("[data-testid='add-task']");
    private final SelenideElement errorMessage = $("[data-testid='error-message']");

    public TaskListPage open() {
        Selenide.open("/");
        taskList.should(exist);
        return this;
    }

    public TaskListPage addTask(String title) {
        titleInput.setValue(title);
        addButton.click();
        return this;
    }

    public TaskListPage markDone(String title) {
        task(title).$(TASK_DONE_CHECKBOX_LOCATOR).setSelected(true);
        return this;
    }

    public TaskListPage markNotDone(String title) {
        task(title).$(TASK_DONE_CHECKBOX_LOCATOR).setSelected(false);
        return this;
    }

    public TaskListPage deleteTask(String title) {
        task(title).$(TASK_DELETE_BUTTON_LOCATOR).click();
        return this;
    }

    /**
     * Makes the page's create-task request fail, to trigger the "Could not add task." error.
     * Replaces window.fetch in the currently open page so every POST request resolves with HTTP 500;
     * other requests (such as loading the list) still go to the real server.
     * Must be called after open(), because loading the page restores the original fetch.
     * No cleanup is needed: the replacement lasts only until the page is reloaded or the browser is closed.
     */
    public TaskListPage simulateCreateFailure() {
        Selenide.executeJavaScript(
                "const original = window.fetch;"
                        + "window.fetch = (url, options) => options && options.method === 'POST'"
                        + " ? Promise.resolve(new Response(null, {status: 500}))"
                        + " : original(url, options);");
        return this;
    }

    public TaskListPage trackCreateRequests() {
        Selenide.executeJavaScript(
                "window.createRequestCount = 0;"
                        + "const original = window.fetch;"
                        + "window.fetch = (url, options) => {"
                        + " if (options && options.method === 'POST') { window.createRequestCount++; }"
                        + " return original(url, options);"
                        + "};");
        return this;
    }

    public TaskListPage shouldNotHaveSentCreateRequest() {
        Long createRequestCount = Selenide.executeJavaScript("return window.createRequestCount;");
        assertThat(createRequestCount).isZero();
        return this;
    }

    public TaskListPage shouldHaveSingleTask(String title) {
        $$(TASK_TITLE_LOCATOR).filterBy(exactText(title)).shouldHave(CollectionCondition.size(1));
        return this;
    }

    public TaskListPage shouldShowEmptyMessage(String expectedText) {
        emptyMessage.shouldBe(visible).shouldHave(exactText(expectedText));
        return this;
    }

    public TaskListPage shouldHaveNoTasks() {
        $$(TASK_ITEM_LOCATOR).shouldHave(CollectionCondition.size(0));
        return this;
    }

    public TaskListPage shouldHaveTasks(String... titles) {
        Arrays.stream(titles).forEach(title -> task(title).shouldBe(exist));
        return this;
    }

    public TaskListPage shouldHaveExactlyTasks(String... titles) {
        $$(TASK_TITLE_LOCATOR).shouldHave(CollectionCondition.exactTextsCaseSensitiveInAnyOrder(titles));
        return this;
    }

    public TaskListPage shouldHaveNoBlankTasks() {
        $$(TASK_TITLE_LOCATOR).filterBy(Condition.empty).shouldHave(CollectionCondition.size(0));
        return this;
    }

    public TaskListPage shouldNotHaveTask(String title) {
        $$(TASK_ITEM_LOCATOR).findBy(text(title)).shouldNot(exist);
        return this;
    }

    public TaskListPage shouldBeNotDone(String title) {
        task(title).$(TASK_DONE_CHECKBOX_LOCATOR).shouldNotBe(Condition.checked);
        shouldNotHaveLineThrough(title);
        return this;
    }

    public TaskListPage shouldBeDone(String title) {
        task(title).$(TASK_DONE_CHECKBOX_LOCATOR).shouldBe(Condition.checked);
        shouldHaveLineThrough(title);
        return this;
    }

    public TaskListPage shouldHaveEmptyTitleInput() {
        titleInput.shouldHave(exactValue(""));
        return this;
    }

    public TaskListPage shouldShowError(String expectedText) {
        errorMessage.shouldBe(visible).shouldHave(exactText(expectedText));
        return this;
    }

    private SelenideElement task(String title) {
        return $$(TASK_ITEM_LOCATOR).findBy(text(title));
    }

    private void shouldHaveLineThrough(String title) {
        task(title).$(TASK_TITLE_LOCATOR).shouldHave(cssValue("text-decoration-line", "line-through"));
    }

    private void shouldNotHaveLineThrough(String title) {
        task(title).$(TASK_TITLE_LOCATOR).shouldNotHave(cssValue("text-decoration-line", "line-through"));
    }
}
