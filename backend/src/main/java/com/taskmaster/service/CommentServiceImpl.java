package com.taskmaster.service;

import com.taskmaster.dto.CommentDTO;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.mapper.CommentMapper;
import com.taskmaster.model.Comment;
import com.taskmaster.model.Task;
import com.taskmaster.repository.CommentRepository;
import com.taskmaster.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final CommentMapper commentMapper;

    public CommentServiceImpl(CommentRepository commentRepository,
                              TaskRepository taskRepository,
                              CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.commentMapper = commentMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDTO> findByTaskId(Long taskId) {
        verifyTaskExists(taskId);
        return commentRepository.findByTaskId(taskId)
                .stream()
                .map(commentMapper::toDTO)
                .toList();
    }

    @Override
    public CommentDTO addComment(Long taskId, CommentDTO dto) {
        Task task = findTaskOrThrow(taskId);
        Comment comment = commentMapper.toEntity(dto);
        comment.setTask(task);
        Comment saved = commentRepository.save(comment);
        return commentMapper.toDTO(saved);
    }

    @Override
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
        commentRepository.delete(comment);
    }

    private Task findTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
    }

    private void verifyTaskExists(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found with id: " + taskId);
        }
    }
}
