package com.example.appsecverificationtarget.landscape.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.time.Instant;

/** Persistent aggregates used by the large landscape fixture. */
public final class LandscapePersistence {
    private LandscapePersistence() {
    }

    @Entity
    @Table(name = "service_portfolios")
    public static class ServicePortfolio {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String serviceCode;
        private String displayName;
        private String exposure;
        private String ownerRole;
        private String lifecycleStatus;
        private long invocationCount;
        private Instant lastInvokedAt;
        protected ServicePortfolio() { }
        public ServicePortfolio(String serviceCode, String displayName, String exposure, String ownerRole, String lifecycleStatus) { this.serviceCode = serviceCode; this.displayName = displayName; this.exposure = exposure; this.ownerRole = ownerRole; this.lifecycleStatus = lifecycleStatus; }
        public String getLifecycleStatus() { return lifecycleStatus; }
        public Long getId() { return id; }
        public String getServiceCode() { return serviceCode; }
        public String getDisplayName() { return displayName; }
        public String getExposure() { return exposure; }
        public String getOwnerRole() { return ownerRole; }
        public long getInvocationCount() { return invocationCount; }
        public Instant getLastInvokedAt() { return lastInvokedAt; }
        public void changeLifecycleStatus(String lifecycleStatus) { this.lifecycleStatus = lifecycleStatus; }
        public void recordInvocation() { this.invocationCount++; this.lastInvokedAt = Instant.now(); }
    }
    public interface ServicePortfolioRepository extends JpaRepository<ServicePortfolio, Long> { Optional<ServicePortfolio> findByServiceCode(String serviceCode); }

    @Entity @Table(name = "api_clients")
    public static class ApiClient {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String clientId; private String channel; private String tenant; private boolean trusted; private String status; private Instant registeredAt;
        protected ApiClient() { }
        public ApiClient(String clientId, String channel, String tenant, boolean trusted) { this.clientId = clientId; this.channel = channel; this.tenant = tenant; this.trusted = trusted; this.status = "ACTIVE"; this.registeredAt = Instant.now(); }
        public Long getId() { return id; }
        public String getClientId() { return clientId; }
        public String getChannel() { return channel; }
        public String getTenant() { return tenant; }
        public boolean isTrusted() { return trusted; }
        public String getStatus() { return status; }
        public Instant getRegisteredAt() { return registeredAt; }
        public void changeStatus(String status) { this.status = status; }
    }
    public interface ApiClientRepository extends JpaRepository<ApiClient, Long> { }

    @Entity @Table(name = "client_credentials")
    public static class ClientCredential {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String clientId; private String credentialLabel; private String status;
        protected ClientCredential() { }
        public ClientCredential(String clientId, String credentialLabel, String status) { this.clientId = clientId; this.credentialLabel = credentialLabel; this.status = status; }
    }
    public interface ClientCredentialRepository extends JpaRepository<ClientCredential, Long> { }

    @Entity @Table(name = "entitlement_roles")
    public static class EntitlementRole {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String roleCode; private String businessOwner; private String scope;
        protected EntitlementRole() { }
        public EntitlementRole(String roleCode, String businessOwner, String scope) { this.roleCode = roleCode; this.businessOwner = businessOwner; this.scope = scope; }
    }
    public interface EntitlementRoleRepository extends JpaRepository<EntitlementRole, Long> { }

    @Entity @Table(name = "workflow_jobs")
    public static class WorkflowJob {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String jobKey; private String status; private String ownerTeam;
        protected WorkflowJob() { }
        public WorkflowJob(String jobKey, String status, String ownerTeam) { this.jobKey = jobKey; this.status = status; this.ownerTeam = ownerTeam; }
    }
    public interface WorkflowJobRepository extends JpaRepository<WorkflowJob, Long> { }

    @Entity @Table(name = "integration_endpoints")
    public static class IntegrationEndpoint {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String systemName; private String baseUrl; private String protocol;
        protected IntegrationEndpoint() { }
        public IntegrationEndpoint(String systemName, String baseUrl, String protocol) { this.systemName = systemName; this.baseUrl = baseUrl; this.protocol = protocol; }
    }
    public interface IntegrationEndpointRepository extends JpaRepository<IntegrationEndpoint, Long> { }

    @Entity @Table(name = "audit_events")
    public static class AuditEvent {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String eventType; private String actor; private String outcome;
        protected AuditEvent() { }
        public AuditEvent(String eventType, String actor, String outcome) { this.eventType = eventType; this.actor = actor; this.outcome = outcome; }
    }
    public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> { }

    @Entity @Table(name = "billing_accounts")
    public static class BillingAccount {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String accountReference; private String tenant; private String currency;
        protected BillingAccount() { }
        public BillingAccount(String accountReference, String tenant, String currency) { this.accountReference = accountReference; this.tenant = tenant; this.currency = currency; }
    }
    public interface BillingAccountRepository extends JpaRepository<BillingAccount, Long> { }

    @Entity @Table(name = "notification_templates")
    public static class NotificationTemplate {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String templateKey; private String channel; private String locale;
        protected NotificationTemplate() { }
        public NotificationTemplate(String templateKey, String channel, String locale) { this.templateKey = templateKey; this.channel = channel; this.locale = locale; }
    }
    public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> { }

    @Entity @Table(name = "data_retention_policies")
    public static class DataRetentionPolicy {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        private String policyKey; private int retentionDays; private String classification;
        protected DataRetentionPolicy() { }
        public DataRetentionPolicy(String policyKey, int retentionDays, String classification) { this.policyKey = policyKey; this.retentionDays = retentionDays; this.classification = classification; }
    }
    public interface DataRetentionPolicyRepository extends JpaRepository<DataRetentionPolicy, Long> { }
}
