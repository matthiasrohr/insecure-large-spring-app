package com.example.appsecverificationtarget.accesscontrol;

import com.example.appsecverificationtarget.domain.AppUserRepository;
import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import com.example.appsecverificationtarget.inputvalidation.ReportLookupDao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminReportController {

    private final AppUserRepository appUserRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final DocumentRecordRepository documentRecordRepository;
    private final ReportLookupDao reportLookupDao;

    public AdminReportController(
            AppUserRepository appUserRepository,
            CustomerOrderRepository customerOrderRepository,
            DocumentRecordRepository documentRecordRepository,
            ReportLookupDao reportLookupDao
    ) {
        this.appUserRepository = appUserRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.documentRecordRepository = documentRecordRepository;
        this.reportLookupDao = reportLookupDao;
    }

    @GetMapping("/report")
    public Map<String, Object> report() {
        return Map.of(
                "users", appUserRepository.count(),
                "orders", customerOrderRepository.count(),
                "documents", documentRecordRepository.count(),
                "tenantStatusCounts", reportLookupDao.statusCountsForTenant()
        );
    }
}
