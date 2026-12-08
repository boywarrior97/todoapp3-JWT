package com.example.todoapp.application.task.dto;

public class TaskRequestDTO {
    private String title;
    private boolean completed;

    public TaskRequestDTO(){}

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setTitle(String title){
        this.title=title;
    }

    public void setCompleted(boolean completed){
        this.completed=completed;
    }
}
