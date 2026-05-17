package com.taskmaster.service;

import com.taskmaster.dto.StatsDTO;
import com.taskmaster.model.Priority;
import com.taskmaster.model.Status;
import com.taskmaster.model.Task;
import com.taskmaster.repository.TagRepository;
import com.taskmaster.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatsServiceImpl implements StatsService {

    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;

    public StatsServiceImpl(TaskRepository taskRepository, TagRepository tagRepository) {
        this.taskRepository = taskRepository;
        this.tagRepository = tagRepository;
    }

    @Override
    public StatsDTO getStats() {
        List<Task> allTasks = taskRepository.findAll();

        // Top-level tasks only for status/priority stats
        List<Task> topLevel = allTasks.stream()
                .filter(t -> t.getParent() == null)
                .toList();

        // Subtasks = tasks that have a parent
        long subtaskCount = allTasks.stream()
                .filter(t -> t.getParent() != null)
                .count();

        LocalDate today = LocalDate.now();

        StatsDTO stats = new StatsDTO();
        stats.setTotalTasks(topLevel.size());
        stats.setTodo(count(topLevel, Status.TODO));
        stats.setInProgress(count(topLevel, Status.IN_PROGRESS));
        stats.setDone(count(topLevel, Status.DONE));
        stats.setLowPriority(countPriority(topLevel, Priority.LOW));
        stats.setMediumPriority(countPriority(topLevel, Priority.MEDIUM));
        stats.setHighPriority(countPriority(topLevel, Priority.HIGH));
        stats.setOverdue(topLevel.stream()
                .filter(t -> t.getDueDate() != null
                        && t.getDueDate().isBefore(today)
                        && t.getStatus() != Status.DONE)
                .count());
        stats.setTotalSubtasks(subtaskCount);
        stats.setTotalTags(tagRepository.count());

        return stats;
    }

    private long count(List<Task> tasks, Status status) {
        return tasks.stream().filter(t -> t.getStatus() == status).count();
    }

    private long countPriority(List<Task> tasks, Priority priority) {
        return tasks.stream().filter(t -> t.getPriority() == priority).count();
    }
}
