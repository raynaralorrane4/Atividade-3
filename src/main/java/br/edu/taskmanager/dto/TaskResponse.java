package br.edu.taskmanager.dto;
import br.edu.taskmanager.entity.TaskStatus;
import br.edu.taskmanager.entity.TaskPriority;
public record TaskResponse(Long id,String title,String description,TaskStatus status,TaskPriority priority) {}
