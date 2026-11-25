package com.example.scaffold.task;

import com.example.scaffold.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 任务 REST 接口：只做参数接收和响应包装，业务逻辑在 Service。
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "任务管理", description = "Task 增删改查示例接口")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "新增任务")
    @PostMapping
    public ApiResponse<Task> create(@Valid @RequestBody TaskCreateRequest request) {
        return ApiResponse.ok(taskService.create(request));
    }

    @Operation(summary = "查询任务详情")
    @GetMapping("/{id}")
    public ApiResponse<Task> getById(@PathVariable Long id) {
        return ApiResponse.ok(taskService.getById(id));
    }

    @Operation(summary = "查询任务列表")
    @GetMapping
    public ApiResponse<List<Task>> list() {
        return ApiResponse.ok(taskService.list());
    }

    @Operation(summary = "修改任务")
    @PutMapping("/{id}")
    public ApiResponse<Task> update(@PathVariable Long id,
                                    @Valid @RequestBody TaskUpdateRequest request) {
        return ApiResponse.ok(taskService.update(id, request));
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ApiResponse.ok();
    }
}
