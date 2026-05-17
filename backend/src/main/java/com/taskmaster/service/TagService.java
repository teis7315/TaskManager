package com.taskmaster.service;

import com.taskmaster.dto.TagDTO;

import java.util.List;

public interface TagService {

    List<TagDTO> findAll();

    TagDTO findById(Long id);

    TagDTO create(TagDTO dto);

    TagDTO update(Long id, TagDTO dto);

    void delete(Long id);

    // Attach / detach a tag from a task
    void addTagToTask(Long taskId, Long tagId);

    void removeTagFromTask(Long taskId, Long tagId);
}
