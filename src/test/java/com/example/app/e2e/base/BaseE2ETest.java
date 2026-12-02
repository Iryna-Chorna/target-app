package com.example.app.e2e.base;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import com.epam.reportportal.selenide.ReportPortalSelenideEventListener;
import com.example.app.e2e.client.TaskApi;
import com.example.app.e2e.config.TestConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseE2ETest {

    private final List<String> ownTitles = new ArrayList<>();

    @BeforeAll
    static void configureSelenide() {
        Configuration.baseUrl = TestConfig.appUrl();
        Configuration.browser = TestConfig.browser();
        Configuration.headless = TestConfig.headless();
    }

    @BeforeEach
    void addReportPortalListener() {
        ReportPortalSelenideEventListener listener = new ReportPortalSelenideEventListener();
        SelenideLogger.addListener("ReportPortal", listener);
    }

    protected String uniqueTitle(String base) {
        String title = base + " " + UUID.randomUUID().toString().substring(0, 8);
        ownTitles.add(title);
        return title;
    }

    @AfterEach
    void deleteOwnTasks() {
        TaskApi.deleteTasksByTitles(ownTitles);
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
