package com.taskmaster.controller;

import com.taskmaster.dto.TagDTO;
import com.taskmaster.service.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public ResponseEntity<List<TagDTO>> getAll() {
        return ResponseEntity.ok(tagService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tagService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TagDTO> create(@Valid @RequestBody TagDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagDTO> update(@PathVariable Long id, @Valid @RequestBody TagDTO dto) {
        return ResponseEntity.ok(tagService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Attach a tag to a task
    @PostMapping("/{tagId}/tasks/{taskId}")
    public ResponseEntity<Void> addToTask(@PathVariable Long tagId, @PathVariable Long taskId) {
        tagService.addTagToTask(taskId, tagId);
        return ResponseEntity.noContent().build();
    }

    // Detach a tag from a task
    @DeleteMapping("/{tagId}/tasks/{taskId}")
    public ResponseEntity<Void> removeFromTask(@PathVariable Long tagId, @PathVariable Long taskId) {
        tagService.removeTagFromTask(taskId, tagId);
        return ResponseEntity.noContent().build();
    }
}
