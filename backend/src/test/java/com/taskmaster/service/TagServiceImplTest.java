package com.taskmaster.service;

import com.taskmaster.dto.TagDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.TagMapper;
import com.taskmaster.model.Tag;
import com.taskmaster.model.Task;
import com.taskmaster.repository.TagRepository;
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
class TagServiceImplTest {

    @Mock private TagRepository tagRepository;
    @Mock private TaskRepository taskRepository;
    @Mock private TagMapper tagMapper;

    @InjectMocks private TagServiceImpl tagService;

    private Tag sampleTag;
    private TagDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleTag = new Tag();
        sampleTag.setName("backend");
        sampleTag.setColor("#4f8ef7");

        sampleDTO = new TagDTO();
        sampleDTO.setId(1L);
        sampleDTO.setName("backend");
        sampleDTO.setColor("#4f8ef7");
    }

    @Test
    void findAll_returnsList() {
        when(tagRepository.findAll()).thenReturn(List.of(sampleTag));
        when(tagMapper.toDTO(sampleTag)).thenReturn(sampleDTO);

        List<TagDTO> result = tagService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("backend");
    }

    @Test
    void create_newName_succeeds() {
        when(tagRepository.existsByName("backend")).thenReturn(false);
        when(tagMapper.toEntity(sampleDTO)).thenReturn(sampleTag);
        when(tagRepository.save(sampleTag)).thenReturn(sampleTag);
        when(tagMapper.toDTO(sampleTag)).thenReturn(sampleDTO);

        TagDTO result = tagService.create(sampleDTO);

        assertThat(result.getName()).isEqualTo("backend");
        verify(tagRepository).save(sampleTag);
    }

    @Test
    void create_duplicateName_throwsException() {
        when(tagRepository.existsByName("backend")).thenReturn(true);

        assertThatThrownBy(() -> tagService.create(sampleDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("backend");
    }

    @Test
    void findById_notFound_throwsException() {
        when(tagRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addTagToTask_bothExist_savesTask() {
        Task task = new Task();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(tagRepository.findById(1L)).thenReturn(Optional.of(sampleTag));

        assertThatCode(() -> tagService.addTagToTask(1L, 1L)).doesNotThrowAnyException();
        verify(taskRepository).save(task);
    }

    @Test
    void addTagToTask_taskNotFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.addTagToTask(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
