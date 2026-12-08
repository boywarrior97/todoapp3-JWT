package com.example.todoapp.application.task.dto;

import java.util.UUID;

public class TaskResponseDTO {

    private UUID id;
    private String title;
    private boolean completed;

    public TaskResponseDTO(UUID id, String title, boolean completed) {
        this.id = id;
        this.title = title;
        this.completed = completed;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }
}
