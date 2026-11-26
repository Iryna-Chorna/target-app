package com.example.app.e2e.base;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.example.app.e2e.client.TaskApi;
import com.example.app.e2e.config.TestConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseE2ETest {

    @BeforeAll
    static void configureSelenide() {
        Configuration.baseUrl = TestConfig.appUrl();
        Configuration.browser = TestConfig.browser();
        Configuration.headless = TestConfig.headless();
    }

    @BeforeEach
    void startWithNoTasks() {
        TaskApi.deleteAllTasks();
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
