
package com.example.todoapp.application.task.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.todoapp.application.task.entity.Task;

public interface TaskRepository extends JpaRepository<Task, UUID>, TaskRepositoryCustom {
    @Query("Select t from Task t where t.completed = true")
    List<Task> findCompletedTasks(); //run this query when taskRepository.findCompletedTasks() is called

    @Query("Select t from Task t where t.completed = false")
    List<Task> findIncompleteTasks(); //run this query when taskRepository.findIncompleteTasks() is called

    @Query("Select t from Task t where t.title = :title")
    List<Task> findByTitle(@Param("title") String title); //run this query when taskRepository.findbyTitle() is called

    @Query("Select t from Task t where t.title LIKE %:keyword%")
    List<Task> searchByTitle(@Param("keyword") String keyword); //run this query when taskRepository.findbyTitle() is called

    @Query(
        value ="SELECT * FROM TASKS WHERE completed = true",
        nativeQuery=true
    )
    List<Task> findCompletedTasksNative();

}
