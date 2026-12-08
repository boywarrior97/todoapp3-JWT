package com.example.todoapp.application.task.dto;

import java.util.List;

public class BulkTaskRequestDTO {

    private List<TaskRequestDTO> tasks;

    public List<TaskRequestDTO> getTasks() {
        return tasks;
    }

    public void setTasks(List<TaskRequestDTO> tasks) {
        this.tasks = tasks;
    }
}