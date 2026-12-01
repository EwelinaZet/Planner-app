package com.planner.planner.service;

import com.planner.planner.dao.HouseholdMemberRepository;
import com.planner.planner.dao.TaskRepository;
import com.planner.planner.dao.UserRepository;
import com.planner.planner.entity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static java.util.Arrays.stream;

@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final HouseholdMemberRepository householdMemberRepository;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       HouseholdMemberRepository householdMemberRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.householdMemberRepository = householdMemberRepository;
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    public List<Task> findAllAssignedTo(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("User not found"));
        return taskRepository.findAllByAssignedUser_Id(user.getId());
    }

    public void toggle(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not fund"));

        HouseholdMember member = householdMemberRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Household not found"));

        Task task = taskRepository.findByIdAndHousehold_Id(id, member.getHouseholdId())
                .orElseThrow(() -> new IllegalArgumentException("Tasks not found"));

        boolean isOwner = member.getRole() == HouseholdRole.OWNER;
        boolean isAssigned = task.getAssignedUser() != null
                && Objects.equals(task.getAssignedUser().getId(), user.getId());


        if(!isOwner && !isAssigned) {
            throw new IllegalArgumentException(
                    "You don't have permissions to change status of this task"
            );
        }

        TaskStatus next = switch (task.getStatus()) {
            case TODO -> TaskStatus.IN_PROGRESS;
            case IN_PROGRESS -> TaskStatus.DONE;
            case DONE -> TaskStatus.TODO;
        };
        task.setStatus(next);
        taskRepository.save(task);
    }

    public void add(String title, String description, String userEmail, Instant startDate, Instant endDate, User assignUser) {

        if (assignUser == null) {
            throw new IllegalArgumentException(
                    "assign null" + assignUser + title
            );
        }

        if(!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Data zakończenia musi być późniejsza niż data rozpoczęcia"
            );
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        HouseholdMember member = householdMemberRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie należy do żadnego gospodarstwa"));

        User assign = userRepository.findByEmail(assignUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStartDate(startDate);
        task.setEndDate(endDate);
        task.setHousehold(member.getHousehold());
        task.setCreatedBy(user);
        task.setAssignedUser(assign);
        taskRepository.save(task);
    }

    public void delete(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not fund"));

        HouseholdMember member = householdMemberRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Household not found"));

        Task task = taskRepository.findByIdAndHousehold_Id(id, member.getHouseholdId())
                .orElseThrow(() -> new IllegalArgumentException("Tasks not found"));

        boolean isOwner = member.getRole() == HouseholdRole.OWNER;
        boolean isAssigned = task.getAssignedUser() != null
                && Objects.equals(task.getAssignedUser().getId(), user.getId());

        if(!isOwner && !isAssigned) {
            throw new IllegalArgumentException(
                    "You don't have permissions to remove this task"
            );
        }

        taskRepository.delete(task);
    }
}