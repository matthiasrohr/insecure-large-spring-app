package com.example.appsecverificationtarget.landscape.persistence;

import com.example.appsecverificationtarget.landscape.RoleCode;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.example.appsecverificationtarget.landscape.persistence.LandscapePersistence.*;

@Component
public class LandscapeDataSeeder implements CommandLineRunner {
    private final ServicePortfolioRepository servicePortfolios;
    private final ApiClientRepository apiClients;
    private final ClientCredentialRepository clientCredentials;
    private final EntitlementRoleRepository entitlementRoles;
    private final WorkflowJobRepository workflowJobs;
    private final IntegrationEndpointRepository integrationEndpoints;
    private final AuditEventRepository auditEvents;
    private final BillingAccountRepository billingAccounts;
    private final NotificationTemplateRepository notificationTemplates;
    private final DataRetentionPolicyRepository dataRetentionPolicies;

    public LandscapeDataSeeder(ServicePortfolioRepository servicePortfolios, ApiClientRepository apiClients,
                               ClientCredentialRepository clientCredentials, EntitlementRoleRepository entitlementRoles,
                               WorkflowJobRepository workflowJobs, IntegrationEndpointRepository integrationEndpoints,
                               AuditEventRepository auditEvents, BillingAccountRepository billingAccounts,
                               NotificationTemplateRepository notificationTemplates, DataRetentionPolicyRepository dataRetentionPolicies) {
        this.servicePortfolios = servicePortfolios; this.apiClients = apiClients; this.clientCredentials = clientCredentials;
        this.entitlementRoles = entitlementRoles; this.workflowJobs = workflowJobs; this.integrationEndpoints = integrationEndpoints;
        this.auditEvents = auditEvents; this.billingAccounts = billingAccounts; this.notificationTemplates = notificationTemplates;
        this.dataRetentionPolicies = dataRetentionPolicies;
    }

    @Override @Transactional
    public void run(String... args) {
        if (servicePortfolios.count() > 0) return;
        List<ServicePortfolio> portfolio = new ArrayList<>();
        RoleCode[] roles = RoleCode.values();
        for (int number = 1; number <= 50; number++) {
            String code = String.format("SVC-%02d", number);
            portfolio.add(new ServicePortfolio(code, "Landscape service " + number,
                    number <= 30 ? "EXPOSED" : "INTERNAL", roles[(number - 1) % roles.length].name(), "ACTIVE"));
        }
        servicePortfolios.saveAll(portfolio);
        for (RoleCode role : roles) entitlementRoles.save(new EntitlementRole(role.name(), "platform-governance", role == RoleCode.ADMIN ? "GLOBAL" : "TENANT"));

        String[][] clients = {
                {"mobile-ios", "MOBILE"}, {"mobile-android", "MOBILE"}, {"customer-spa", "SPA"}, {"admin-spa", "SPA"},
                {"partner-portal", "WEB_PORTAL"}, {"support-desk", "BACKOFFICE"}, {"reporting-cli", "CLI"}, {"batch-import", "BATCH"},
                {"erp-connector", "SERVER_TO_SERVER"}, {"crm-connector", "SERVER_TO_SERVER"}, {"webhook-consumer", "WEBHOOK"}, {"retail-kiosk", "KIOSK"}
        };
        for (String[] client : clients) {
            apiClients.save(new ApiClient(client[0], client[1], "northwind-local", !"WEBHOOK".equals(client[1])));
            clientCredentials.save(new ClientCredential(client[0], client[0] + "-credential", "ACTIVE"));
        }
        workflowJobs.saveAll(List.of(new WorkflowJob("daily-reconciliation", "SCHEDULED", "finance"), new WorkflowJob("partner-import", "READY", "operations"), new WorkflowJob("retention-sweep", "SCHEDULED", "compliance")));
        integrationEndpoints.saveAll(List.of(new IntegrationEndpoint("ERP", "http://erp.local", "REST"), new IntegrationEndpoint("CRM", "http://crm.local", "REST"), new IntegrationEndpoint("ANALYTICS", "http://analytics.local", "EVENT")));
        auditEvents.saveAll(List.of(new AuditEvent("CLIENT_REGISTERED", "admin", "SUCCESS"), new AuditEvent("POLICY_CHANGED", "compliance", "SUCCESS"), new AuditEvent("EXPORT_CREATED", "analyst", "SUCCESS")));
        billingAccounts.saveAll(List.of(new BillingAccount("BA-1000", "northwind-local", "EUR"), new BillingAccount("BA-1001", "contoso-local", "USD"), new BillingAccount("BA-1002", "fabrikam-local", "GBP")));
        notificationTemplates.saveAll(List.of(new NotificationTemplate("ORDER_READY", "EMAIL", "en"), new NotificationTemplate("PAYMENT_DUE", "PUSH", "de"), new NotificationTemplate("CASE_UPDATED", "IN_APP", "en")));
        dataRetentionPolicies.saveAll(List.of(new DataRetentionPolicy("AUDIT", 2555, "CONFIDENTIAL"), new DataRetentionPolicy("SUPPORT", 365, "INTERNAL"), new DataRetentionPolicy("ANALYTICS", 90, "RESTRICTED")));
    }
}
