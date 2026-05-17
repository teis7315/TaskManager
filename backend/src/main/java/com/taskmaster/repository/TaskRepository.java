package com.taskmaster.repository;

import com.taskmaster.model.Priority;
import com.taskmaster.model.Status;
import com.taskmaster.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(Status status);

    List<Task> findByPriority(Priority priority);

    List<Task> findByStatusAndPriority(Status status, Priority priority);

    List<Task> findByParentId(Long parentId);

    // Only return top-level tasks (no subtasks) for the main list
    List<Task> findByParentIsNull();
}
