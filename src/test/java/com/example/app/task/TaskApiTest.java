package com.example.app.task;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void createThenListReturnsTask() throws Exception {
        mvc.perform(post("/api/tasks")
                .contentType("application/json")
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
                .contentType("application/json")
                .content("{\"title\":\"  \"}"))
           .andExpect(status().isBadRequest());
    }

    @Test
    void patchMarksTaskDone() throws Exception {
        mvc.perform(post("/api/tasks")
                .contentType("application/json")
                .content("{\"title\":\"Finish stage 2\"}"))
           .andExpect(status().isCreated());

        mvc.perform(patch("/api/tasks/1")
                .contentType("application/json")
                .content("{\"done\":true}"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void patchUnknownTaskReturnsNotFound() throws Exception {
        mvc.perform(patch("/api/tasks/9999")
                .contentType("application/json")
                .content("{\"done\":true}"))
           .andExpect(status().isNotFound());
    }

    @Test
    void deleteUnknownTaskReturnsNotFound() throws Exception {
        mvc.perform(delete("/api/tasks/9999"))
           .andExpect(status().isNotFound());
    }
}
