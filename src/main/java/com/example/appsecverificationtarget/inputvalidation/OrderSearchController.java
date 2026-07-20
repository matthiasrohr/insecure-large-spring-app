package com.example.appsecverificationtarget.inputvalidation;

import com.example.appsecverificationtarget.domain.CustomerOrder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderSearchController {

    private final OrderLookupDao orderLookupDao;

    public OrderSearchController(OrderLookupDao orderLookupDao) {
        this.orderLookupDao = orderLookupDao;
    }

    @GetMapping("/search")
    public List<OrderSummary> search(@RequestParam String email) {
        return orderLookupDao.findByOwnerEmail(email)
                .stream()
                .map(OrderSummary::from)
                .toList();
    }

    @GetMapping("/status-feed")
    public Map<String, List<OrderSummary>> statusFeed() {
        return Map.of(
                "paid", orderLookupDao.paidOrders().stream().map(OrderSummary::from).toList(),
                "regional", orderLookupDao.configuredRegionOrders().stream().map(OrderSummary::from).toList()
        );
    }

    public record OrderSummary(
            Long id,
            String owner,
            String itemName,
            String status,
            BigDecimal totalAmount,
            String region,
            String tenant,
            String customerComment,
            String attachmentName
    ) {
        public static OrderSummary from(CustomerOrder order) {
            return new OrderSummary(
                    order.getId(),
                    order.getOwner().getUsername(),
                    order.getItemName(),
                    order.getStatus(),
                    order.getTotalAmount(),
                    order.getRegion(),
                    order.getTenant(),
                    order.getCustomerComment(),
                    order.getAttachmentName()
            );
        }
    }
}
