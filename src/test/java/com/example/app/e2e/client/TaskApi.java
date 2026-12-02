package com.example.app.e2e.client;

import static io.restassured.RestAssured.given;

import com.example.app.e2e.config.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class TaskApi {

    private static final String TASKS = "/api/tasks";
    private static final String TASK_BY_ID = "/api/tasks/{id}";

    private TaskApi() {
    }

    public static long createTask(String title) {
        Map<String, String> requestBody = Map.of("title", title);
        return spec()
                .body(requestBody)
                .post(TASKS)
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    public static void markTaskDone(long id) {
        Map<String, Boolean> requestBody = Map.of("done", true);
        spec()
                .body(requestBody)
                .patch(TASK_BY_ID, id)
                .then().statusCode(200);
    }

    public static void deleteTasksByTitles(Collection<String> titles) {
        List<Map<String, Object>> tasks = spec()
                .get(TASKS)
                .then().statusCode(200)
                .extract().jsonPath().getList("$");
        tasks.stream()
                .filter(task -> {
                    Object title = task.get("title");
                    return titles.contains(title);
                })
                .map(task -> ((Number) task.get("id")).longValue())
                .forEach(TaskApi::deleteTask);
    }

    public static void deleteAllTasks() {
        List<Long> ids = spec()
                .get(TASKS)
                .then().statusCode(200)
                .extract().jsonPath().getList("id", Long.class);
        ids.forEach(TaskApi::deleteTask);
    }

    private static void deleteTask(long id) {
        spec().delete(TASK_BY_ID, id).then().statusCode(204);
    }

    private static RequestSpecification spec() {
        String baseUri = TestConfig.appUrl();
        RequestSpecification requestSpec = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .build();
        return given(requestSpec);
    }
}
