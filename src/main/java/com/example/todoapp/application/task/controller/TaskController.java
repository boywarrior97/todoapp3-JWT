package com.example.todoapp.application.task.controller;
import java.util.List;

import java.util.UUID;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.todoapp.application.task.service.TaskService;

import com.example.todoapp.application.task.dto.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.RequestParam;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
public class TaskController {
    
    @Autowired 
    private TaskService taskService;

    
    @PostMapping("/tasks")
    public String createTask(@RequestBody TaskRequestDTO request){
        return taskService.createTask(request);
    }

    @PostMapping("/tasks/bulk")
    public List<TaskResponseDTO> createBulkTasks(
            @RequestBody BulkTaskRequestDTO request) {
        return taskService.saveAll(request);
        
    }

    @GetMapping("/tasks")
    public List<TaskResponseDTO> readTasks(){
        return taskService.readTasks();
    }

    @GetMapping("/tasks/completed")
    public List<TaskResponseDTO> readCompletedTasks(){
        return taskService.readCompletedTasks();
    }

    @GetMapping("/tasks/completed/criteria")
    public List<TaskResponseDTO> getCompletedTasksCriteria() {
        return taskService.readCompletedTasksCriteria();
    }

    @GetMapping("/tasks/paginated")
    public Page<TaskResponseDTO> getPaginatedTasks(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size) {

        Pageable pageable = PageRequest.of(page,size);

        return taskService.readTasksPaginated(pageable);
    }

    @GetMapping("/tasks/completed/native")
    public List<TaskResponseDTO> getCompletedTasksNative() {
        return taskService.readCompletedTasksNative();
    }

    @GetMapping("/tasks/{id}")
    public TaskResponseDTO readTask(@PathVariable UUID id){
        return taskService.readTask(id);
    }

    @GetMapping("/tasks/search")
    public Page<TaskResponseDTO> searchTasks(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false, defaultValue="noFilter") String filter,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String direction,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
            Pageable pageable = PageRequest.of(page,size);

            return taskService.searchTasks(keyword, filter, sortBy, direction, pageable);
        }

    @PutMapping("/tasks/{id}")
    public String updateTask(@PathVariable UUID id, @RequestBody TaskRequestDTO request){
        return taskService.updateTask(id, request);
    }

    @DeleteMapping("/tasks/{id}")
    public String deleteTask(@PathVariable UUID id){
        return taskService.deleteTask(id);
    }
}
