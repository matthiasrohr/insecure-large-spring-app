package com.example.appsecverificationtarget.clean;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CleanProjectService {

    private final CleanProjectRepository cleanProjectRepository;
    private final PasswordEncoder passwordEncoder;

    public CleanProjectService(CleanProjectRepository cleanProjectRepository, PasswordEncoder passwordEncoder) {
        this.cleanProjectRepository = cleanProjectRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<CleanProjectResponse> listFor(String username) {
        return cleanProjectRepository.findOwnedBy(username)
                .stream()
                .map(CleanProjectResponse::from)
                .toList();
    }

    @Transactional
    public CleanProjectResponse createFor(String username, CleanProjectRequest request) {
        CleanProject project = new CleanProject(
                username,
                request.name(),
                request.referenceCode(),
                passwordEncoder.encode(request.apiSecret())
        );
        return CleanProjectResponse.from(cleanProjectRepository.save(project));
    }
}
