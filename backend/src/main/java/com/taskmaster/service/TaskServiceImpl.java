package com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.TaskMapper;
import com.taskmaster.model.Priority;
import com.taskmaster.model.Status;
import com.taskmaster.model.Task;
import com.taskmaster.pattern.StatusTransitionValidator;
import com.taskmaster.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final StatusTransitionValidator statusTransitionValidator;

    public TaskServiceImpl(TaskRepository taskRepository,
                           TaskMapper taskMapper,
                           StatusTransitionValidator statusTransitionValidator) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.statusTransitionValidator = statusTransitionValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> findAll() {
        return taskRepository.findByParentIsNull()
                .stream()
                .map(taskMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> findByStatus(Status status) {
        return taskRepository.findByStatus(status)
                .stream()
                .filter(t -> t.getParent() == null)
                .map(taskMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> findByPriority(Priority priority) {
        return taskRepository.findByPriority(priority)
                .stream()
                .filter(t -> t.getParent() == null)
                .map(taskMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> findByStatusAndPriority(Status status, Priority priority) {
        return taskRepository.findByStatusAndPriority(status, priority)
                .stream()
                .filter(t -> t.getParent() == null)
                .map(taskMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDTO findById(Long id) {
        Task task = findTaskOrThrow(id);
        return taskMapper.toDTO(task);
    }

    @Override
    public TaskDTO create(TaskDTO dto) {
        Task task = taskMapper.toEntity(dto);
        Task saved = taskRepository.save(task);
        return taskMapper.toDTO(saved);
    }

    @Override
    public TaskDTO update(Long id, TaskDTO dto) {
        Task task = findTaskOrThrow(id);

        if (dto.getStatus() != null && !statusTransitionValidator.isValid(task.getStatus(), dto.getStatus())) {
            throw new IllegalArgumentException(
                "Invalid status transition from " + task.getStatus() + " to " + dto.getStatus()
            );
        }

        taskMapper.updateEntityFromDTO(dto, task);
        Task saved = taskRepository.save(task);
        return taskMapper.toDTO(saved);
    }

    @Override
    public void delete(Long id) {
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }
}
