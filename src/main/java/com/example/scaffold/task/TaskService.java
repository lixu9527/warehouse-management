package com.example.scaffold.task;

import com.example.scaffold.common.BusinessException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 任务业务逻辑（内存版）。
 * Controller 不写业务逻辑，统一放到 Service。
 */
@Service
public class TaskService {

    private final Map<Long, Task> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Task create(TaskCreateRequest request) {
        Task task = new Task(nextId.getAndIncrement(), request.getTitle(), request.getDescription(), false);
        store.put(task.getId(), task);
        return task;
    }

    public Task getById(Long id) {
        Task task = store.get(id);
        if (task == null) {
            throw new BusinessException(404, "任务不存在: " + id);
        }
        return task;
    }

    public List<Task> list() {
        List<Task> tasks = new ArrayList<>(store.values());
        tasks.sort(Comparator.comparing(Task::getId));
        return tasks;
    }

    public Task update(Long id, TaskUpdateRequest request) {
        Task task = getById(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getDone() != null) {
            task.setDone(request.getDone());
        }
        return task;
    }

    public void delete(Long id) {
        getById(id);
        store.remove(id);
    }
}
