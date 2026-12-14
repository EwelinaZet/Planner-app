package com.planner.planner.rest;

import com.planner.planner.dao.HouseholdInvitationRepository;
import com.planner.planner.dao.UserRepository;
import com.planner.planner.dto.CreateInvitationRequest;
import com.planner.planner.dto.InvitationPreviewResponse;
import com.planner.planner.dto.InvitationResponse;
import com.planner.planner.service.HouseholdInvitationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class HouseholdInvitationController {
    private final HouseholdInvitationService householdInvitationService;
    private final UserRepository userRepository;

    public HouseholdInvitationController(HouseholdInvitationService householdInvitationService, HouseholdInvitationRepository householdInvitationRepository, UserRepository userRepository) {
        this.householdInvitationService = householdInvitationService;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/household-invitation")
    @ResponseStatus(HttpStatus.CREATED)
    public InvitationResponse create(@Valid @RequestBody CreateInvitationRequest request, Authentication authentication) {
        return householdInvitationService.create(authentication.getName(), request.email());
    }

    @GetMapping("/api/invitations/{code}")
    public InvitationPreviewResponse preview(@PathVariable String code) {
       return householdInvitationService.getPreview(code);
    }

    @GetMapping("/api/household-invitation")
    public List<InvitationResponse> list(Authentication authentication) {
        Long userId = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found: " + authentication.getName()))
                .getId();
        return householdInvitationService.findAllForUserHousehold(userId);
    }
}
