package com.example.appsecverificationtarget.accesscontrol;

import com.example.appsecverificationtarget.domain.DocumentRecord;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import com.example.appsecverificationtarget.inputvalidation.DocumentSearchController.DocumentSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentDecisionController {

    private final DocumentRecordRepository documentRecordRepository;

    public DocumentDecisionController(DocumentRecordRepository documentRecordRepository) {
        this.documentRecordRepository = documentRecordRepository;
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<DocumentSummary> release(@PathVariable Long id, Authentication authentication) {
        return documentRecordRepository.findById(id)
                .map(document -> releaseIfAllowed(document, authentication))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private ResponseEntity<DocumentSummary> releaseIfAllowed(DocumentRecord document, Authentication authentication) {
        boolean admin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        boolean owner = document.getOwner().getUsername().equals(authentication.getName());
        if (!admin && !owner) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        document.setClassification("PUBLIC");
        return ResponseEntity.ok(DocumentSummary.from(documentRecordRepository.save(document)));
    }
}
