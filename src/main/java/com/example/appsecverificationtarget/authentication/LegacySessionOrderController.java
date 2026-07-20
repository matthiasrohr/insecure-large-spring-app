package com.example.appsecverificationtarget.authentication;

import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
import com.example.appsecverificationtarget.inputvalidation.OrderSearchController.OrderSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/legacy-session")
public class LegacySessionOrderController {

    private final HomegrownSessionService homegrownSessionService;
    private final CustomerOrderRepository customerOrderRepository;

    public LegacySessionOrderController(HomegrownSessionService homegrownSessionService, CustomerOrderRepository customerOrderRepository) {
        this.homegrownSessionService = homegrownSessionService;
        this.customerOrderRepository = customerOrderRepository;
    }

    @GetMapping("/orders")
    public ResponseEntity<Map<String, Object>> orders(@RequestParam String token) {
        return homegrownSessionService.resolve(token)
                .map(user -> {
                    List<OrderSummary> orders = customerOrderRepository.findByOwnerIdOrderById(user.getId())
                            .stream()
                            .map(OrderSummary::from)
                            .toList();
                    return ResponseEntity.ok(Map.<String, Object>of(
                            "user", user.getUsername(),
                            "orders", orders
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.<String, Object>of("status", "not-found")));
    }
}
