package com.example.appsecverificationtarget.accesscontrol;

import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
import com.example.appsecverificationtarget.inputvalidation.OrderSearchController.OrderSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderAccessController {

    private final CustomerOrderRepository customerOrderRepository;

    public OrderAccessController(CustomerOrderRepository customerOrderRepository) {
        this.customerOrderRepository = customerOrderRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderSummary> get(@PathVariable Long id) {
        return customerOrderRepository.findById(id)
                .map(OrderSummary::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/owned")
    public ResponseEntity<OrderSummary> getOwned(@PathVariable Long id, Authentication authentication) {
        return customerOrderRepository.findById(id)
                .map(order -> {
                    boolean admin = authentication.getAuthorities()
                            .stream()
                            .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
                    boolean owner = order.getOwner().getUsername().equals(authentication.getName());
                    if (admin || owner) {
                        return ResponseEntity.ok(OrderSummary.from(order));
                    }
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).<OrderSummary>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
