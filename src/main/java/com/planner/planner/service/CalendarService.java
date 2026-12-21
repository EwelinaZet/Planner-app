package com.planner.planner.service;

import com.planner.planner.dao.TaskRepository;
import com.planner.planner.dao.UserRepository;
import com.planner.planner.dto.CalendarEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
public class CalendarService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public CalendarService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public List<CalendarEvent> getEvents(Instant from, Instant to) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Long userId = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found: " + authentication.getName()))
                .getId();

        return taskRepository.findAllByAssignedUser_IdAndStartDateLessThanAndEndDateGreaterThan(userId, to, from)
                .stream()
                .map(task -> new CalendarEvent(
                        task.getId(),
                        task.getTitle(),
                        task.getStartDate(),
                        task.getEndDate(),
                        task.getStatus()
                ))
                .toList();
    }
}
