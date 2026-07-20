package com.example.appsecverificationtarget.web;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import com.example.appsecverificationtarget.domain.CustomerOrder;
import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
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
import java.math.BigDecimal;
import java.util.List;

@Controller
public class OrderManagementController {

    private final CustomerOrderRepository customerOrderRepository;
    private final AppUserRepository appUserRepository;
    private final UiModelSupport uiModelSupport;
    private final BusinessFileStorage businessFileStorage;

    public OrderManagementController(
            CustomerOrderRepository customerOrderRepository,
            AppUserRepository appUserRepository,
            UiModelSupport uiModelSupport,
            BusinessFileStorage businessFileStorage
    ) {
        this.customerOrderRepository = customerOrderRepository;
        this.appUserRepository = appUserRepository;
        this.uiModelSupport = uiModelSupport;
        this.businessFileStorage = businessFileStorage;
    }

    @GetMapping("/orders")
    public String orders(Authentication authentication, Model model) {
        uiModelSupport.addAccount(model, authentication, "orders");
        List<CustomerOrder> orders = isAdmin(authentication)
                ? customerOrderRepository.findAll()
                : customerOrderRepository.findByOwnerUsernameOrderById(authentication.getName());
        model.addAttribute("orders", orders.stream().map(WebUiController.OrderRow::from).toList());
        return "orders";
    }

    @GetMapping("/orders/new")
    public String newOrder(Authentication authentication, Model model) {
        uiModelSupport.addAccount(model, authentication, "orders");
        model.addAttribute("mode", "create");
        model.addAttribute("order", new OrderForm(null, "", "PENDING", BigDecimal.ZERO, "eu-central", "", null, null, null));
        return "order-form";
    }

    @PostMapping("/orders")
    public String create(
            Authentication authentication,
            @RequestParam String itemName,
            @RequestParam String status,
            @RequestParam BigDecimal totalAmount,
            @RequestParam String region,
            @RequestParam(required = false) String customerComment,
            @RequestParam(required = false) MultipartFile attachment,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        AppUser owner = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        CustomerOrder order = new CustomerOrder(
                owner,
                itemName,
                status,
                totalAmount,
                region,
                "northwind-local"
        );
        order.setCustomerComment(customerComment);
        CustomerOrder saved = customerOrderRepository.save(order);
        applyAttachment(saved, attachment);
        redirectAttributes.addAttribute("created", "true");
        return "redirect:/orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        CustomerOrder order = customerOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        uiModelSupport.addAccount(model, authentication, "orders");
        model.addAttribute("order", OrderForm.from(order));
        return "order-detail";
    }

    @GetMapping("/orders/{id}/edit")
    public String edit(@PathVariable Long id, Authentication authentication, Model model) {
        CustomerOrder order = loadAllowedOrder(id, authentication);
        uiModelSupport.addAccount(model, authentication, "orders");
        model.addAttribute("mode", "edit");
        model.addAttribute("order", OrderForm.from(order));
        return "order-form";
    }

    @PostMapping("/orders/{id}")
    public String update(
            @PathVariable Long id,
            Authentication authentication,
            @RequestParam String itemName,
            @RequestParam String status,
            @RequestParam BigDecimal totalAmount,
            @RequestParam String region,
            @RequestParam(required = false) String customerComment,
            @RequestParam(required = false) MultipartFile attachment,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        CustomerOrder order = loadAllowedOrder(id, authentication);
        order.setItemName(itemName);
        order.setStatus(status);
        order.setTotalAmount(totalAmount);
        order.setRegion(region);
        order.setCustomerComment(customerComment);
        customerOrderRepository.save(order);
        applyAttachment(order, attachment);
        redirectAttributes.addAttribute("updated", "true");
        return "redirect:/orders";
    }

    @PostMapping("/orders/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        CustomerOrder order = loadAllowedOrder(id, authentication);
        customerOrderRepository.delete(order);
        redirectAttributes.addAttribute("deleted", "true");
        return "redirect:/orders";
    }

    private CustomerOrder loadAllowedOrder(Long id, Authentication authentication) {
        CustomerOrder order = customerOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!isAdmin(authentication) && !order.getOwner().getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return order;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private void applyAttachment(CustomerOrder order, MultipartFile attachment) throws IOException {
        BusinessFileStorage.StoredFile storedFile = businessFileStorage.store("orders", order.getId(), attachment);
        if (storedFile == null) {
            return;
        }
        order.setAttachmentName(storedFile.fileName());
        order.setAttachmentContentType(storedFile.contentType());
        order.setAttachmentPath(storedFile.path());
        customerOrderRepository.save(order);
    }

    public record OrderForm(
            Long id,
            String itemName,
            String status,
            BigDecimal totalAmount,
            String region,
            String customerComment,
            String attachmentName,
            String attachmentContentType,
            String attachmentPath
    ) {
        public static OrderForm from(CustomerOrder order) {
            return new OrderForm(
                    order.getId(),
                    order.getItemName(),
                    order.getStatus(),
                    order.getTotalAmount(),
                    order.getRegion(),
                    order.getCustomerComment(),
                    order.getAttachmentName(),
                    order.getAttachmentContentType(),
                    order.getAttachmentPath()
            );
        }
    }
}
