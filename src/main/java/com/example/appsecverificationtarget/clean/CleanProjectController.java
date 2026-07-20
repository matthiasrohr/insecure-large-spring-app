package com.example.appsecverificationtarget.clean;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clean/projects")
public class CleanProjectController {

    private final CleanProjectService cleanProjectService;

    public CleanProjectController(CleanProjectService cleanProjectService) {
        this.cleanProjectService = cleanProjectService;
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public List<CleanProjectResponse> list(Authentication authentication) {
        return cleanProjectService.listFor(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public CleanProjectResponse create(Authentication authentication, @Valid @RequestBody CleanProjectRequest request) {
        return cleanProjectService.createFor(authentication.getName(), request);
    }
}
