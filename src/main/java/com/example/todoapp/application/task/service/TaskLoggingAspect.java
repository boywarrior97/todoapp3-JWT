package com.example.todoapp.application.task.service;

import com.example.todoapp.application.task.annotation.TaskAction;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TaskLoggingAspect{
    
    @Before("@annotation(taskAction)")
    public void logTaskAction(TaskAction taskAction) {

        System.out.println(
            "Task operation triggered: "+taskAction.value());
    }
}
