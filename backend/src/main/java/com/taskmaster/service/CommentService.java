package com.taskmaster.service;

import com.taskmaster.dto.CommentDTO;

import java.util.List;

public interface CommentService {

    List<CommentDTO> findByTaskId(Long taskId);

    CommentDTO addComment(Long taskId, CommentDTO dto);

    void deleteComment(Long commentId);
}
