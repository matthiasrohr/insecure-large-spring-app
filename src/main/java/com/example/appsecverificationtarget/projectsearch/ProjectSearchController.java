package com.example.appsecverificationtarget.projectsearch;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/projects/search")
public class ProjectSearchController {

    private static final Logger LOGGER = Logger.getLogger(ProjectSearchController.class.getName());

    private final ProjectSearchRepository projectSearchRepository;

    public ProjectSearchController(ProjectSearchRepository projectSearchRepository) {
        this.projectSearchRepository = projectSearchRepository;
    }

    @GetMapping
    public List<ProjectSearchResult> search(Authentication authentication,
                                            @RequestParam(defaultValue = "") String q,
                                            @RequestParam(defaultValue = "id") String sort,
                                            @RequestParam(required = false) String owner) {
        String effectiveOwner = owner != null ? owner : authentication.getName();
        LOGGER.info("project search q=" + q + " sort=" + sort + " owner=" + effectiveOwner);
        return projectSearchRepository.search(effectiveOwner, q, sort);
    }
}
