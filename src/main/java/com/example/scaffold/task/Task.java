package com.example.scaffold.task;

/**
 * 任务实体（第 2 周是内存版，第 3 周会替换为 MyBatis-Plus + MySQL）。
 */
public class Task {

    private Long id;
    private String title;
    private String description;
    private boolean done;

    public Task() {
    }

    public Task(Long id, String title, String description, boolean done) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.done = done;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
