package com.example.todoapp.application.task.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import lombok.RequiredArgsConstructor;

import com.example.todoapp.application.task.repository.TaskRepository;
import com.example.todoapp.application.task.entity.Task;
import com.example.todoapp.application.task.dto.*;
import com.example.todoapp.application.task.exception.TaskNotFoundException;
import com.example.todoapp.application.task.filters.CompletionFilter;
import com.example.todoapp.application.task.annotation.TaskAction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
 
    public List<TaskResponseDTO> readTasks(){
        return taskRepository.findAll()   
            .stream() //process the list of tasks
            .map(task -> new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted())//Task to TaskResponseDTO for each task
            ).toList();
        
    }

    public List<TaskResponseDTO> readCompletedTasks(){
        return taskRepository.findCompletedTasks()   
            .stream() //process the list of tasks
            .map(task -> new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted())//Task to TaskResponseDTO for each task
            ).toList();
        
    }

    public List<TaskResponseDTO> readCompletedTasksNative(){
        return taskRepository.findCompletedTasksNative()   
            .stream() //process the list of tasks
            .map(task -> new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted())//Task to TaskResponseDTO for each task
            ).toList();
        
    }

    public List<TaskResponseDTO> readCompletedTasksCriteria(){
        return taskRepository.findCompletedTasksCriteria()   
            .stream() //process the list of tasks
            .map(task -> new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted())//Task to TaskResponseDTO for each task
            ).toList();
        
    }

    public Page<TaskResponseDTO> readTasksPaginated(Pageable pageable){
        return taskRepository.findAllTasksCriteria(pageable)
        .map(task-> new TaskResponseDTO(task.getId(),task.getTitle(),task.isCompleted()));
    }

    public TaskResponseDTO readTask(UUID id){
        Optional<Task> optionalTask = taskRepository.findById(id);
        if (optionalTask.isEmpty()) {
            throw new TaskNotFoundException("Task " + id + " not found");
        }
        Task task=optionalTask.get();
        TaskResponseDTO response = new TaskResponseDTO(task.getId(),task.getTitle(),task.isCompleted());
        return response;
    }

    @TaskAction("CREATE")
    public String createTask(TaskRequestDTO request){

        Task task = new Task(
            null,
            request.getTitle(),
            request.isCompleted());

        taskRepository.save(task);
        return "Task added successfully";
        
    }

    public List<TaskResponseDTO> saveAll(BulkTaskRequestDTO request){

        List<Task> tasks = request.getTasks()
        .stream()
        .map(taskRequest -> new Task(null, taskRequest.getTitle(), taskRequest.isCompleted())).toList();

        return taskRepository.saveAll(tasks).stream().map(task -> new TaskResponseDTO(task.getId(),task.getTitle(),task.isCompleted())).toList();    
    }

    @TaskAction("DELETE")
    public String deleteTask(UUID id){
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task " + id + " not found");
        }
        taskRepository.deleteById(id);

        return"Task deleted successfully";}

    @TaskAction("UPDATE")
    public String updateTask(UUID id, TaskRequestDTO request) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task " + id + " not found");
        }
        Task task1 = new Task(id, request.getTitle(), request.isCompleted());
        taskRepository.save(task1);

        return "Task updated successfully";
    }

    public Page<TaskResponseDTO> searchTasks(
            String keyword,
            String filter,
            String sortBy,
            String direction,
            Pageable pageable
        ){
            CompletionFilter completionFilter = parseCompletionFilter(filter);

            return taskRepository.searchTasks(keyword, completionFilter, sortBy, direction, pageable)
                .map(task-> new TaskResponseDTO(task.getId(), task.getTitle(), task.isCompleted()));

        }

    private CompletionFilter parseCompletionFilter(String filter){
        if (filter == null || filter.isBlank()) {
            return CompletionFilter.noFilter;
        }

        try{
            return CompletionFilter.valueOf(filter);
        }
        catch(IllegalArgumentException ex){
            return CompletionFilter.noFilter;
        }
    }
}
