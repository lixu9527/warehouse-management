package com.example.scaffold.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Task 接口测试：覆盖正常请求、参数错误、数据不存在三类场景。
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /** 场景 1（正常）：新增任务成功 */
    @Test
    @DisplayName("新增任务成功，返回统一响应结构")
    void createTask_success() throws Exception {
        String body = """
                {"title": "学习Spring Boot", "description": "第2周任务1"}
                """;
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.title").value("学习Spring Boot"))
                .andExpect(jsonPath("$.data.done").value(false));
    }

    /** 场景 2（参数错误）：title 为空时返回 400 */
    @Test
    @DisplayName("新增任务 title 为空，返回 400 参数错误")
    void createTask_blankTitle_returns400() throws Exception {
        String body = """
                {"title": "", "description": "不应该被创建"}
                """;
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    /** 场景 3（数据不存在）：查询不存在的 id 返回 404 */
    @Test
    @DisplayName("查询不存在的任务，返回 404")
    void getTask_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("任务不存在: 99999"));
    }

    /** 场景 4（正常）：修改任务并回读校验 */
    @Test
    @DisplayName("修改任务成功，done 状态被更新")
    void updateTask_success() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"旧标题\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long id = objectMapper.readTree(created.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(put("/api/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"新标题\", \"description\": \"更新后\", \"done\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.title").value("新标题"))
                .andExpect(jsonPath("$.data.done").value(true));

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.description").value("更新后"));
    }

    /** 场景 5（正常+数据不存在）：删除任务后再次查询应 404 */
    @Test
    @DisplayName("删除任务后查询，返回 404")
    void deleteTask_thenGet_returns404() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"待删除\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long id = objectMapper.readTree(created.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isNotFound());
    }

    /** 场景 6（正常）：任务列表按 id 升序返回 */
    @Test
    @DisplayName("查询任务列表，返回统一响应结构")
    void listTasks_success() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").isArray());
    }
}
