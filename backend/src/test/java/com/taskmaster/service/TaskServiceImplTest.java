package com.taskmaster.service;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.TaskMapper;
import com.taskmaster.model.Priority;
import com.taskmaster.model.Status;
import com.taskmaster.model.Task;
import com.taskmaster.pattern.StatusTransitionValidator;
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
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private StatusTransitionValidator statusTransitionValidator;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;
    private TaskDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleTask = new Task();
        sampleTask.setTitle("Test Task");
        sampleTask.setStatus(Status.TODO);
        sampleTask.setPriority(Priority.MEDIUM);

        sampleDTO = new TaskDTO();
        sampleDTO.setId(1L);
        sampleDTO.setTitle("Test Task");
        sampleDTO.setStatus(Status.TODO);
        sampleDTO.setPriority(Priority.MEDIUM);
    }

    @Test
    void findAll_returnsListOfDTOs() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));
        when(taskMapper.toDTO(sampleTask)).thenReturn(sampleDTO);

        List<TaskDTO> result = taskService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Task");
    }

    @Test
    void findById_taskExists_returnsDTO() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskMapper.toDTO(sampleTask)).thenReturn(sampleDTO);

        TaskDTO result = taskService.findById(1L);

        assertThat(result.getTitle()).isEqualTo("Test Task");
    }

    @Test
    void findById_taskNotFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_validDTO_returnsSavedDTO() {
        when(taskMapper.toEntity(sampleDTO)).thenReturn(sampleTask);
        when(taskRepository.save(sampleTask)).thenReturn(sampleTask);
        when(taskMapper.toDTO(sampleTask)).thenReturn(sampleDTO);

        TaskDTO result = taskService.create(sampleDTO);

        assertThat(result.getTitle()).isEqualTo("Test Task");
        verify(taskRepository).save(sampleTask);
    }

    @Test
    void delete_taskExists_deletesSuccessfully() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        assertThatCode(() -> taskService.delete(1L)).doesNotThrowAnyException();
        verify(taskRepository).delete(sampleTask);
    }

    @Test
    void delete_taskNotFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_invalidStatusTransition_throwsIllegalArgument() {
        // sampleTask is TODO, trying to jump directly to DONE
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(statusTransitionValidator.isValid(Status.TODO, Status.DONE)).thenReturn(false);

        TaskDTO updateDTO = new TaskDTO();
        updateDTO.setTitle("Updated");
        updateDTO.setStatus(Status.DONE);

        assertThatThrownBy(() -> taskService.update(1L, updateDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    void update_validStatusTransition_updatesSuccessfully() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(statusTransitionValidator.isValid(Status.TODO, Status.IN_PROGRESS)).thenReturn(true);
        when(taskRepository.save(sampleTask)).thenReturn(sampleTask);
        when(taskMapper.toDTO(sampleTask)).thenReturn(sampleDTO);

        TaskDTO updateDTO = new TaskDTO();
        updateDTO.setTitle("Updated");
        updateDTO.setStatus(Status.IN_PROGRESS);

        TaskDTO result = taskService.update(1L, updateDTO);

        assertThat(result).isNotNull();
        verify(taskMapper).updateEntityFromDTO(updateDTO, sampleTask);
    }

    @Test
    void findByStatus_returnFilteredTasks() {
        when(taskRepository.findByStatus(Status.TODO)).thenReturn(List.of(sampleTask));
        when(taskMapper.toDTO(sampleTask)).thenReturn(sampleDTO);

        List<TaskDTO> result = taskService.findByStatus(Status.TODO);

        assertThat(result).hasSize(1);
    }
}
