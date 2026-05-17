package com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.TaskMapper;
import com.taskmaster.model.Status;
import com.taskmaster.model.Task;
import com.taskmaster.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SubtaskServiceImpl implements SubtaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public SubtaskServiceImpl(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> findByParentId(Long parentId) {
        findTaskOrThrow(parentId);
        return taskRepository.findByParentId(parentId)
                .stream()
                .map(taskMapper::toDTO)
                .toList();
    }

    @Override
    public TaskDTO createSubtask(Long parentId, TaskDTO dto) {
        Task parent = findTaskOrThrow(parentId);
        if (parent.getParent() != null) {
            throw new IllegalArgumentException("Subtasks cannot have their own subtasks");
        }
        Task subtask = taskMapper.toEntity(dto);
        subtask.setParent(parent);
        return taskMapper.toDTO(taskRepository.save(subtask));
    }

    @Override
    public TaskDTO updateSubtaskStatus(Long subtaskId, Status status) {
        Task subtask = findTaskOrThrow(subtaskId);
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        subtask.setStatus(status);
        return taskMapper.toDTO(taskRepository.save(subtask));
    }

    @Override
    public void deleteSubtask(Long subtaskId) {
        Task subtask = findTaskOrThrow(subtaskId);
        taskRepository.delete(subtask);
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }
}
