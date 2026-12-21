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

    public HouseholdInvitationController(HouseholdInvitationService householdInvitationService, HouseholdInvitationRepository householdInvitationRepository) {
        this.householdInvitationService = householdInvitationService;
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
    public List<InvitationResponse> list() {
        return householdInvitationService.findAllForUserHousehold();
    }
}
