package com.planner.planner.service;

import com.planner.planner.dao.HouseholdMemberRepository;
import com.planner.planner.dao.UserRepository;
import com.planner.planner.dto.HouseholdMemberResponse;
import com.planner.planner.entity.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HouseholdMemberService {
    private final HouseholdMemberRepository householdMemberRepository;
    private final UserRepository userRepository;

    public HouseholdMemberService(HouseholdMemberRepository householdMemberRepository, UserRepository userRepository) {
        this.householdMemberRepository = householdMemberRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public List<HouseholdMemberResponse> findAllMembersInSameHouseholdAsUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Long userId = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found: " + authentication.getName()))
                .getId();

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "User not found: " + userId));

        return householdMemberRepository
                .findAllMembersInSameHouseholdAsUser(user)
                .stream()
                .map(member -> new HouseholdMemberResponse(
                        member.getId(),
                        member.getUser().getId(),
                        member.getUser().getFirstName(),
                        member.getUser().getLastName(),
                        member.getRole()
                ))
                .toList();
    }
}