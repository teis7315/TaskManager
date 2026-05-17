package com.taskmaster.service;

import com.taskmaster.dto.TagDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.TagMapper;
import com.taskmaster.model.Tag;
import com.taskmaster.model.Task;
import com.taskmaster.repository.TagRepository;
import com.taskmaster.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final TaskRepository taskRepository;
    private final TagMapper tagMapper;

    public TagServiceImpl(TagRepository tagRepository,
                          TaskRepository taskRepository,
                          TagMapper tagMapper) {
        this.tagRepository = tagRepository;
        this.taskRepository = taskRepository;
        this.tagMapper = tagMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagDTO> findAll() {
        return tagRepository.findAll()
                .stream()
                .map(tagMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TagDTO findById(Long id) {
        return tagMapper.toDTO(findTagOrThrow(id));
    }

    @Override
    public TagDTO create(TagDTO dto) {
        if (tagRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("A tag with name '" + dto.getName() + "' already exists");
        }
        Tag saved = tagRepository.save(tagMapper.toEntity(dto));
        return tagMapper.toDTO(saved);
    }

    @Override
    public TagDTO update(Long id, TagDTO dto) {
        Tag tag = findTagOrThrow(id);
        tag.setName(dto.getName());
        if (dto.getColor() != null) tag.setColor(dto.getColor());
        return tagMapper.toDTO(tagRepository.save(tag));
    }

    @Override
    public void delete(Long id) {
        Tag tag = findTagOrThrow(id);
        // Remove tag from all tasks before deleting
        tag.getTasks().forEach(task -> task.getTags().remove(tag));
        tagRepository.delete(tag);
    }

    @Override
    public void addTagToTask(Long taskId, Long tagId) {
        Task task = findTaskOrThrow(taskId);
        Tag tag = findTagOrThrow(tagId);
        task.getTags().add(tag);
        taskRepository.save(task);
    }

    @Override
    public void removeTagFromTask(Long taskId, Long tagId) {
        Task task = findTaskOrThrow(taskId);
        Tag tag = findTagOrThrow(tagId);
        task.getTags().remove(tag);
        taskRepository.save(task);
    }

    private Tag findTagOrThrow(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));
    }

    private Task findTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
    }
}
