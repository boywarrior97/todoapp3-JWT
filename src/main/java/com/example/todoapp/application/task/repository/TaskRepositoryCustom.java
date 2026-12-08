package com.example.todoapp.application.task.repository;

import java.util.List;

import com.example.todoapp.application.task.entity.Task;
import com.example.todoapp.application.task.filters.CompletionFilter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskRepositoryCustom {
    List<Task> findCompletedTasksCriteria();

    Page<Task> findAllTasksCriteria(Pageable pageable);

    Page<Task> searchTasks(
        String keyword,
        CompletionFilter completionFilter,
        String sortBy,
        String direction,
        Pageable pageable
    );
}
