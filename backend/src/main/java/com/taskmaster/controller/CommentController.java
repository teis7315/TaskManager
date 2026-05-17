package com.taskmaster.controller;

import com.taskmaster.dto.CommentDTO;
import com.taskmaster.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public ResponseEntity<List<CommentDTO>> getByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(commentService.findByTaskId(taskId));
    }

    @PostMapping
    public ResponseEntity<CommentDTO> addComment(@PathVariable Long taskId,
                                                  @Valid @RequestBody CommentDTO dto) {
        CommentDTO created = commentService.addComment(taskId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long taskId,
                                               @PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }
}
