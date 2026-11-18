package com.example.app.e2e.pages;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

/** Page Object for the Task Manager main page. */
public class TaskListPage {

    private static final String TASK_ITEM = "[data-testid='task-item']";

    private final SelenideElement taskList = $("[data-testid='task-list']");
    private final SelenideElement emptyMessage = $("[data-testid='empty-message']");

    public TaskListPage open() {
        // Relative path: the base URL comes from local.properties (see TestConfig)
        Selenide.open("/");
        taskList.should(exist);
        return this;
    }

    public TaskListPage shouldShowEmptyMessage(String expectedText) {
        emptyMessage.shouldBe(visible).shouldHave(exactText(expectedText));
        return this;
    }

    public TaskListPage shouldHaveNoTasks() {
        $$(TASK_ITEM).shouldHave(CollectionCondition.size(0));
        return this;
    }
}
