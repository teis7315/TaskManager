package com.taskmaster.mapper;

import com.taskmaster.dto.SubtaskDTO;
import com.taskmaster.dto.TaskDTO;
import com.taskmaster.model.Task;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class TaskMapper {

    private final TagMapper tagMapper;

    public TaskMapper(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    public TaskDTO toDTO(Task task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());

        // Parent reference (just the ID, no deep nesting)
        if (task.getParent() != null) {
            dto.setParentId(task.getParent().getId());
        }

        // Subtasks as lightweight DTOs
        dto.setSubtasks(
            task.getSubtasks().stream()
                .map(this::toSubtaskDTO)
                .collect(Collectors.toList())
        );

        // Tags
        dto.setTags(
            task.getTags().stream()
                .map(tagMapper::toDTO)
                .collect(Collectors.toSet())
        );

        return dto;
    }

    public Task toEntity(TaskDTO dto) {
        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus() != null ? dto.getStatus() : com.taskmaster.model.Status.TODO);
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : com.taskmaster.model.Priority.MEDIUM);
        task.setDueDate(dto.getDueDate());
        return task;
    }

    public void updateEntityFromDTO(TaskDTO dto, Task task) {
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        if (dto.getStatus() != null) task.setStatus(dto.getStatus());
        if (dto.getPriority() != null) task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());
    }

    private SubtaskDTO toSubtaskDTO(Task subtask) {
        SubtaskDTO dto = new SubtaskDTO();
        dto.setId(subtask.getId());
        dto.setTitle(subtask.getTitle());
        dto.setStatus(subtask.getStatus());
        dto.setPriority(subtask.getPriority());
        dto.setDueDate(subtask.getDueDate());
        return dto;
    }
}
