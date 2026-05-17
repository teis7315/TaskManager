package com.taskmaster.controller;

import com.taskmaster.dto.TaskDTO;
import com.taskmaster.model.Status;
import com.taskmaster.service.SubtaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks/{taskId}/subtasks")
public class SubtaskController {

    private final SubtaskService subtaskService;

    public SubtaskController(SubtaskService subtaskService) {
        this.subtaskService = subtaskService;
    }

    @GetMapping
    public ResponseEntity<List<TaskDTO>> getByParent(@PathVariable Long taskId) {
        return ResponseEntity.ok(subtaskService.findByParentId(taskId));
    }

    @PostMapping
    public ResponseEntity<TaskDTO> create(@PathVariable Long taskId,
                                          @Valid @RequestBody TaskDTO dto) {
        TaskDTO created = subtaskService.createSubtask(taskId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Accepts: { "status": "DONE" } as a plain map to avoid DTO deserialization issues
    @PatchMapping("/{subtaskId}/status")
    public ResponseEntity<TaskDTO> updateStatus(@PathVariable Long taskId,
                                                @PathVariable Long subtaskId,
                                                @RequestBody Map<String, String> body) {
        Status status = Status.valueOf(body.get("status"));
        TaskDTO updated = subtaskService.updateSubtaskStatus(subtaskId, status);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{subtaskId}")
    public ResponseEntity<Void> delete(@PathVariable Long taskId,
                                       @PathVariable Long subtaskId) {
        subtaskService.deleteSubtask(subtaskId);
        return ResponseEntity.noContent().build();
    }
}
