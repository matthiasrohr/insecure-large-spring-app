package com.example.appsecverificationtarget.inputvalidation;

import com.example.appsecverificationtarget.domain.DocumentRecord;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentSearchController {

    private final DocumentLookupDao documentLookupDao;
    private final DocumentRecordRepository documentRecordRepository;

    public DocumentSearchController(DocumentLookupDao documentLookupDao, DocumentRecordRepository documentRecordRepository) {
        this.documentLookupDao = documentLookupDao;
        this.documentRecordRepository = documentRecordRepository;
    }

    @GetMapping("/search")
    public List<DocumentSummary> search(@RequestParam String tag) {
        return documentLookupDao.findByTag(tag)
                .stream()
                .map(DocumentSummary::from)
                .toList();
    }

    @GetMapping("/public-feed")
    public List<DocumentSummary> publicFeed() {
        return documentLookupDao.publicDocuments()
                .stream()
                .map(DocumentSummary::from)
                .toList();
    }

    @GetMapping("/safe-search")
    public List<DocumentSummary> safeSearch(@RequestParam String tag) {
        return documentRecordRepository.findByTagParameterized(tag)
                .stream()
                .map(DocumentSummary::from)
                .toList();
    }

    public record DocumentSummary(
            Long id,
            String owner,
            String title,
            String tag,
            String storageName,
            String classification
    ) {
        public static DocumentSummary from(DocumentRecord document) {
            return new DocumentSummary(
                    document.getId(),
                    document.getOwner().getUsername(),
                    document.getTitle(),
                    document.getTag(),
                    document.getStorageName(),
                    document.getClassification()
            );
        }
    }
}
