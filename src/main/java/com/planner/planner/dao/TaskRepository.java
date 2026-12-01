package com.planner.planner.dao;

import com.planner.planner.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByAssignedUser_IdAndStartDateLessThanAndEndDateGreaterThan(
            Long userId,
            Instant to,
            Instant from
    );

    List<Task> findAllByAssignedUser_Id(
            Long userId
    );

    Optional<Task> findByIdAndHousehold_Id(Long id, Long householdId);
}
