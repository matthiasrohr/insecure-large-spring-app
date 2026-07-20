package com.example.appsecverificationtarget.web;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import com.example.appsecverificationtarget.domain.DocumentRecord;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
public class DocumentManagementController {

    private final DocumentRecordRepository documentRecordRepository;
    private final AppUserRepository appUserRepository;
    private final UiModelSupport uiModelSupport;
    private final BusinessFileStorage businessFileStorage;

    public DocumentManagementController(
            DocumentRecordRepository documentRecordRepository,
            AppUserRepository appUserRepository,
            UiModelSupport uiModelSupport,
            BusinessFileStorage businessFileStorage
    ) {
        this.documentRecordRepository = documentRecordRepository;
        this.appUserRepository = appUserRepository;
        this.uiModelSupport = uiModelSupport;
        this.businessFileStorage = businessFileStorage;
    }

    @GetMapping("/documents")
    public String documents(Authentication authentication, Model model) {
        uiModelSupport.addAccount(model, authentication, "documents");
        List<DocumentRecord> documents = isAdmin(authentication)
                ? documentRecordRepository.findAll()
                : documentRecordRepository.findByOwnerUsernameOrderById(authentication.getName());
        model.addAttribute("documents", documents.stream().map(WebUiController.DocumentRow::from).toList());
        return "documents";
    }

    @GetMapping("/documents/new")
    public String newDocument(Authentication authentication, Model model) {
        uiModelSupport.addAccount(model, authentication, "documents");
        model.addAttribute("mode", "create");
        model.addAttribute("document", new DocumentForm(null, "", "public", "draft.txt", "INTERNAL", "", null, null, null));
        return "document-form";
    }

    @PostMapping("/documents")
    public String create(
            Authentication authentication,
            @RequestParam String title,
            @RequestParam String tag,
            @RequestParam String storageName,
            @RequestParam String classification,
            @RequestParam String content,
            @RequestParam(required = false) MultipartFile upload,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        AppUser owner = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        DocumentRecord document = new DocumentRecord(
                owner,
                title,
                tag,
                storageName,
                classification,
                content
        );
        DocumentRecord saved = documentRecordRepository.save(document);
        applyUpload(saved, upload);
        redirectAttributes.addAttribute("created", "true");
        return "redirect:/documents";
    }

    @GetMapping("/documents/{id}/edit")
    public String edit(@PathVariable Long id, Authentication authentication, Model model) {
        DocumentRecord document = loadAllowedDocument(id, authentication);
        uiModelSupport.addAccount(model, authentication, "documents");
        model.addAttribute("mode", "edit");
        model.addAttribute("document", DocumentForm.from(document));
        return "document-form";
    }

    @PostMapping("/documents/{id}")
    public String update(
            @PathVariable Long id,
            Authentication authentication,
            @RequestParam String title,
            @RequestParam String tag,
            @RequestParam String storageName,
            @RequestParam String classification,
            @RequestParam String content,
            @RequestParam(required = false) MultipartFile upload,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        DocumentRecord document = loadAllowedDocument(id, authentication);
        document.setTitle(title);
        document.setTag(tag);
        document.setStorageName(storageName);
        document.setClassification(classification);
        document.setContent(content);
        documentRecordRepository.save(document);
        applyUpload(document, upload);
        redirectAttributes.addAttribute("updated", "true");
        return "redirect:/documents";
    }

    @PostMapping("/documents/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        DocumentRecord document = loadAllowedDocument(id, authentication);
        documentRecordRepository.delete(document);
        redirectAttributes.addAttribute("deleted", "true");
        return "redirect:/documents";
    }

    private DocumentRecord loadAllowedDocument(Long id, Authentication authentication) {
        DocumentRecord document = documentRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!isAdmin(authentication) && !document.getOwner().getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return document;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private void applyUpload(DocumentRecord document, MultipartFile upload) throws IOException {
        BusinessFileStorage.StoredFile storedFile = businessFileStorage.store("documents", document.getId(), upload);
        if (storedFile == null) {
            return;
        }
        document.setUploadName(storedFile.fileName());
        document.setUploadContentType(storedFile.contentType());
        document.setUploadPath(storedFile.path());
        documentRecordRepository.save(document);
    }

    public record DocumentForm(
            Long id,
            String title,
            String tag,
            String storageName,
            String classification,
            String content,
            String uploadName,
            String uploadContentType,
            String uploadPath
    ) {
        public static DocumentForm from(DocumentRecord document) {
            return new DocumentForm(
                    document.getId(),
                    document.getTitle(),
                    document.getTag(),
                    document.getStorageName(),
                    document.getClassification(),
                    document.getContent(),
                    document.getUploadName(),
                    document.getUploadContentType(),
                    document.getUploadPath()
            );
        }
    }
}
