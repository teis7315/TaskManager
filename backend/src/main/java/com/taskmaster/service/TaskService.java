package com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.model.Priority;
import com.taskmaster.model.Status;

import java.util.List;

public interface TaskService {

    List<TaskDTO> findAll();

    List<TaskDTO> findByStatus(Status status);

    List<TaskDTO> findByPriority(Priority priority);

    List<TaskDTO> findByStatusAndPriority(Status status, Priority priority);

    TaskDTO findById(Long id);

    TaskDTO create(TaskDTO dto);

    TaskDTO update(Long id, TaskDTO dto);

    void delete(Long id);
}
