package com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.TaskMapper;
import com.taskmaster.model.Task;
import com.taskmaster.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubtaskServiceImplTest {

    @Mock private TaskRepository taskRepository;
    @Mock private TaskMapper taskMapper;

    @InjectMocks private SubtaskServiceImpl subtaskService;

    private Task parentTask;
    private TaskDTO subtaskDTO;

    @BeforeEach
    void setUp() {
        parentTask = new Task();
        parentTask.setTitle("Parent Task");

        subtaskDTO = new TaskDTO();
        subtaskDTO.setTitle("Subtask");
    }

    @Test
    void createSubtask_validParent_succeeds() {
        Task subtaskEntity = new Task();
        subtaskEntity.setTitle("Subtask");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(parentTask));
        when(taskMapper.toEntity(subtaskDTO)).thenReturn(subtaskEntity);
        when(taskRepository.save(subtaskEntity)).thenReturn(subtaskEntity);
        when(taskMapper.toDTO(subtaskEntity)).thenReturn(subtaskDTO);

        TaskDTO result = subtaskService.createSubtask(1L, subtaskDTO);

        assertThat(result.getTitle()).isEqualTo("Subtask");
        assertThat(subtaskEntity.getParent()).isEqualTo(parentTask);
        verify(taskRepository).save(subtaskEntity);
    }

    @Test
    void createSubtask_parentNotFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subtaskService.createSubtask(99L, subtaskDTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createSubtask_parentIsAlsoSubtask_throwsException() {
        Task grandparent = new Task();
        parentTask.setParent(grandparent); // parentTask is already a subtask

        when(taskRepository.findById(1L)).thenReturn(Optional.of(parentTask));

        assertThatThrownBy(() -> subtaskService.createSubtask(1L, subtaskDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Subtasks cannot have their own subtasks");
    }

    @Test
    void findByParentId_parentNotFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subtaskService.findByParentId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteSubtask_exists_deletesSuccessfully() {
        Task subtask = new Task();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(subtask));

        assertThatCode(() -> subtaskService.deleteSubtask(1L)).doesNotThrowAnyException();
        verify(taskRepository).delete(subtask);
    }

    @Test
    void findByParentId_returnsSubtasks() {
        Task subtask = new Task();
        subtask.setTitle("Subtask");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(parentTask));
        when(taskRepository.findByParentId(1L)).thenReturn(List.of(subtask));
        when(taskMapper.toDTO(subtask)).thenReturn(subtaskDTO);

        List<TaskDTO> result = subtaskService.findByParentId(1L);

        assertThat(result).hasSize(1);
    }
}
