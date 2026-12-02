package com.example.app.api.task;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.app.task.TaskRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {

    private static final String JSON = "application/json";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void clearTasks() {
        repository.deleteAll();
    }

    @Test
    void createThenListReturnsTask() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(JSON)
                        .content("{\"title\":\"Learn MCP\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Learn MCP"))
                .andExpect(jsonPath("$.done").value(false));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Learn MCP"));
    }

    @Test
    void createWithBlankTitleReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithMissingTitleReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchMarksTaskNotDone() throws Exception {
        long id = createTask("Undo me");
        String url = "/api/tasks/" + id;

        mvc.perform(patch(url)
                        .contentType(JSON)
                        .content("{\"done\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));

        mvc.perform(patch(url)
                        .contentType(JSON)
                        .content("{\"done\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void deleteTaskReturnsNoContent() throws Exception {
        long id = createTask("Remove me");
        String url = "/api/tasks/" + id;
        String removedTaskFilter = "$[?(@.id == " + id + ")]";

        mvc.perform(delete(url))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(removedTaskFilter).isEmpty());
    }

    @Test
    void patchMarksTaskDone() throws Exception {
        long id = createTask("Finish stage 2");
        String url = "/api/tasks/" + id;

        mvc.perform(patch(url)
                        .contentType(JSON)
                        .content("{\"done\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void patchUnknownTaskReturnsNotFound() throws Exception {
        mvc.perform(patch("/api/tasks/9999")
                        .contentType(JSON)
                        .content("{\"done\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUnknownTaskReturnsNotFound() throws Exception {
        mvc.perform(delete("/api/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    private long createTask(String title) throws Exception {
        String body = "{\"title\":\"" + title + "\"}";
        MvcResult result = mvc.perform(post("/api/tasks")
                        .contentType(JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        String response = result.getResponse().getContentAsString();
        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }
}
