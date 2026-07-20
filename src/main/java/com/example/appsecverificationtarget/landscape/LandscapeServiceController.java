package com.example.appsecverificationtarget.landscape;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Thirty deliberate API entries, one for each externally exposed landscape service. */
@RestController
@RequestMapping("/api/landscape")
public class LandscapeServiceController {
    private final Map<String, ExposedLandscapeService> services;
    private final LandscapeExposureSupport exposureSupport;

    public LandscapeServiceController(List<ExposedLandscapeService> services, LandscapeExposureSupport exposureSupport) {
        this.services = services.stream().collect(Collectors.toUnmodifiableMap(ExposedLandscapeService::serviceCode, Function.identity()));
        this.exposureSupport = exposureSupport;
    }

    private Map<String, Object> invoke(String serviceCode) { return services.get(serviceCode).execute(); }
    private Map<String, Object> append(String serviceCode, Map<String, Object> exposure) { Map<String, Object> response = new LinkedHashMap<>(invoke(serviceCode)); response.putAll(exposure); return response; }

    @GetMapping("/client-onboarding") @PreAuthorize("hasAnyRole('ADMIN','CLIENT_MANAGER')") public Map<String, Object> clientOnboarding(@RequestParam String q) { return append("SVC-01", exposureSupport.searchPortfolio("SVC-01", q)); }
    @GetMapping("/client-profile") @PreAuthorize("hasAnyRole('ADMIN','CLIENT_MANAGER')") public Map<String, Object> clientProfile(@RequestParam String q) { return append("SVC-02", exposureSupport.searchPortfolio("SVC-02", q)); }
    @GetMapping("/client-credential") @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')") public Map<String, Object> clientCredential(@RequestParam String q) { return append("SVC-03", exposureSupport.searchPortfolio("SVC-03", q)); }
    @GetMapping("/entitlements") @PreAuthorize("hasAnyRole('ADMIN','TENANT_ADMIN')") public Map<String, Object> entitlements(@RequestParam String q) { return append("SVC-04", exposureSupport.searchPortfolio("SVC-04", q)); }
    @GetMapping("/tenant-provisioning") @PreAuthorize("hasAnyRole('ADMIN','TENANT_ADMIN')") public Map<String, Object> tenantProvisioning(@RequestParam String q) { return append("SVC-05", exposureSupport.searchPortfolio("SVC-05", q)); }
    @GetMapping("/catalog") @PreAuthorize("hasAnyRole('ADMIN','CATALOG_MANAGER')") public Map<String, Object> catalog(@RequestParam String q) { return append("SVC-06", exposureSupport.searchPortfolio("SVC-06", q)); }
    @GetMapping("/product-availability") @PreAuthorize("hasAnyRole('ADMIN','CATALOG_MANAGER')") public Map<String, Object> productAvailability(@RequestParam String q) { return append("SVC-07", exposureSupport.searchPortfolio("SVC-07", q)); }
    @GetMapping("/order-intake") @PreAuthorize("hasAnyRole('USER','ADMIN')") public Map<String, Object> orderIntake(@RequestParam String q) { return append("SVC-08", exposureSupport.searchPortfolio("SVC-08", q)); }
    @GetMapping("/order-tracking") @PreAuthorize("hasAnyRole('USER','ADMIN')") public Map<String, Object> orderTracking(@RequestParam String q) { return append("SVC-09", exposureSupport.searchPortfolio("SVC-09", q)); }
    @GetMapping("/billing") @PreAuthorize("hasAnyRole('ADMIN','BILLING')") public Map<String, Object> billing(@RequestParam String q) { return append("SVC-10", exposureSupport.searchPortfolio("SVC-10", q)); }
    @GetMapping("/invoices") @PreAuthorize("hasAnyRole('ADMIN','BILLING')") public Map<String, Object> invoices(@RequestParam String url) { return append("SVC-11", exposureSupport.fetchRemote(url)); }
    @GetMapping("/payments") @PreAuthorize("hasAnyRole('ADMIN','BILLING')") public Map<String, Object> payments(@RequestParam String url) { return append("SVC-12", exposureSupport.fetchRemote(url)); }
    @GetMapping("/partner-directory") @PreAuthorize("hasAnyRole('ADMIN','PARTNER')") public Map<String, Object> partnerDirectory(@RequestParam String url) { return append("SVC-13", exposureSupport.fetchRemote(url)); }
    @GetMapping("/partner-settlement") @PreAuthorize("hasAnyRole('ADMIN','PARTNER')") public Map<String, Object> partnerSettlement(@RequestParam String url) { return append("SVC-14", exposureSupport.fetchRemote(url)); }
    @GetMapping("/support-cases") @PreAuthorize("hasAnyRole('ADMIN','SUPPORT')") public Map<String, Object> supportCases(@RequestParam String xml) throws Exception { return append("SVC-15", exposureSupport.parseXml(xml)); }
    @GetMapping("/knowledge-base") @PreAuthorize("hasAnyRole('ADMIN','SUPPORT')") public Map<String, Object> knowledgeBase(@RequestParam String xml) throws Exception { return append("SVC-16", exposureSupport.parseXml(xml)); }
    @GetMapping("/notifications") @PreAuthorize("hasAnyRole('ADMIN','OPERATIONS')") public Map<String, Object> notifications(@RequestParam String xml) throws Exception { return append("SVC-17", exposureSupport.parseXml(xml)); }
    @GetMapping("/workflows") @PreAuthorize("hasAnyRole('ADMIN','OPERATIONS')") public Map<String, Object> workflows(@RequestParam String xml) throws Exception { return append("SVC-18", exposureSupport.parseXml(xml)); }
    @GetMapping("/reporting") @PreAuthorize("hasAnyRole('ADMIN','ANALYST')") public Map<String, Object> reporting(@RequestParam String name) throws Exception { return append("SVC-19", exposureSupport.runTool(name)); }
    @GetMapping("/analytics") @PreAuthorize("hasAnyRole('ADMIN','ANALYST')") public Map<String, Object> analytics(@RequestParam String name) throws Exception { return append("SVC-20", exposureSupport.runTool(name)); }
    @GetMapping("/audit-trail") @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')") public Map<String, Object> auditTrail(@RequestParam String name) throws Exception { return append("SVC-21", exposureSupport.readDocument(name)); }
    @GetMapping("/compliance-evidence") @PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE')") public Map<String, Object> complianceEvidence(@RequestParam String name) throws Exception { return append("SVC-22", exposureSupport.readDocument(name)); }
    @GetMapping("/retention-policies") @PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE')") public org.springframework.http.ResponseEntity<Void> retentionPolicies(@RequestParam String target) { invoke("SVC-23"); return exposureSupport.redirectTo(target); }
    @GetMapping("/integrations") @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')") public org.springframework.http.ResponseEntity<Void> integrations(@RequestParam String target) { invoke("SVC-24"); return exposureSupport.redirectTo(target); }
    @GetMapping("/webhooks") @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')") public Map<String, Object> webhooks() { return invoke("SVC-25"); }
    @GetMapping("/identity-lookup") @PreAuthorize("hasRole('ADMIN')") public Map<String, Object> identityLookup() { return invoke("SVC-26"); }
    @GetMapping("/access-reviews") @PreAuthorize("hasRole('ADMIN')") public Map<String, Object> accessReviews() { return invoke("SVC-27"); }
    @GetMapping("/operations-console") @PreAuthorize("hasAnyRole('ADMIN','OPERATIONS')") public Map<String, Object> operationsConsole() { return invoke("SVC-28"); }
    @GetMapping("/capacity-planning") @PreAuthorize("hasAnyRole('ADMIN','OPERATIONS')") public Map<String, Object> capacityPlanning() { return invoke("SVC-29"); }
    @GetMapping("/release-management") @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')") public Map<String, Object> releaseManagement() { return invoke("SVC-30"); }
}
