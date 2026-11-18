package com.example.app.e2e;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

public abstract class BaseE2ETest {

    @BeforeAll
    static void configureSelenide() {
        Configuration.baseUrl = TestConfig.appUrl();
        Configuration.browser = TestConfig.browser();
        Configuration.headless = TestConfig.headless();
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
