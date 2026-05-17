package com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.model.Status;

import java.util.List;

public interface SubtaskService {

    List<TaskDTO> findByParentId(Long parentId);

    TaskDTO createSubtask(Long parentId, TaskDTO dto);

    TaskDTO updateSubtaskStatus(Long subtaskId, Status status);

    void deleteSubtask(Long subtaskId);
}
