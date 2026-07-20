package com.example.appsecverificationtarget.web;

import com.example.appsecverificationtarget.domain.CustomerOrder;
import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
import com.example.appsecverificationtarget.domain.DocumentRecord;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class WebUiController {

    private final AppUserRepository appUserRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final DocumentRecordRepository documentRecordRepository;
    private final UiModelSupport uiModelSupport;

    public WebUiController(
            AppUserRepository appUserRepository,
            CustomerOrderRepository customerOrderRepository,
            DocumentRecordRepository documentRecordRepository,
            UiModelSupport uiModelSupport
    ) {
        this.appUserRepository = appUserRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.documentRecordRepository = documentRecordRepository;
        this.uiModelSupport = uiModelSupport;
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        boolean admin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        List<OrderRow> orders = (admin ? customerOrderRepository.findAll() : customerOrderRepository.findByOwnerUsernameOrderById(authentication.getName()))
                .stream()
                .map(OrderRow::from)
                .toList();
        List<DocumentRow> documents = (admin ? documentRecordRepository.findAll() : documentRecordRepository.findByOwnerUsernameOrderById(authentication.getName()))
                .stream()
                .map(DocumentRow::from)
                .toList();

        uiModelSupport.addAccount(model, authentication, "dashboard");
        model.addAttribute("userCount", appUserRepository.count());
        model.addAttribute("orderCount", orders.size());
        model.addAttribute("documentCount", documents.size());
        model.addAttribute("orders", orders);
        model.addAttribute("documents", documents);
        return "dashboard";
    }

    public record OrderRow(
            Long id,
            String owner,
            String itemName,
            String status,
            BigDecimal totalAmount,
            String region,
            String customerComment,
            String attachmentName
    ) {
        public static OrderRow from(CustomerOrder order) {
            return new OrderRow(
                    order.getId(),
                    order.getOwner().getUsername(),
                    order.getItemName(),
                    order.getStatus(),
                    order.getTotalAmount(),
                    order.getRegion(),
                    order.getCustomerComment(),
                    order.getAttachmentName()
            );
        }
    }

    public record DocumentRow(Long id, String owner, String title, String classification, String tag, String storageName, String uploadName) {
        public static DocumentRow from(DocumentRecord document) {
            return new DocumentRow(
                    document.getId(),
                    document.getOwner().getUsername(),
                    document.getTitle(),
                    document.getClassification(),
                    document.getTag(),
                    document.getStorageName(),
                    document.getUploadName()
            );
        }
    }
}
