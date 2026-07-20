package com.example.appsecverificationtarget.landscape.client;

import org.springframework.stereotype.Component;

/** Channel adapters model distinct callers without making network calls. */
public final class ClientAdapters {
    private ClientAdapters() { }
    private abstract static class BaseClientAdapter implements ClientAdapter {
        private final String clientId; private final String channel;
        private BaseClientAdapter(String clientId, String channel) { this.clientId = clientId; this.channel = channel; }
        public String clientId() { return clientId; }
        public String channel() { return channel; }
    }
    @Component public static class IosMobileClient extends BaseClientAdapter { public IosMobileClient() { super("mobile-ios", "MOBILE"); } }
    @Component public static class AndroidMobileClient extends BaseClientAdapter { public AndroidMobileClient() { super("mobile-android", "MOBILE"); } }
    @Component public static class CustomerSpaClient extends BaseClientAdapter { public CustomerSpaClient() { super("customer-spa", "SPA"); } }
    @Component public static class AdminSpaClient extends BaseClientAdapter { public AdminSpaClient() { super("admin-spa", "SPA"); } }
    @Component public static class PartnerPortalClient extends BaseClientAdapter { public PartnerPortalClient() { super("partner-portal", "WEB_PORTAL"); } }
    @Component public static class SupportDeskClient extends BaseClientAdapter { public SupportDeskClient() { super("support-desk", "BACKOFFICE"); } }
    @Component public static class ReportingCliClient extends BaseClientAdapter { public ReportingCliClient() { super("reporting-cli", "CLI"); } }
    @Component public static class BatchImportClient extends BaseClientAdapter { public BatchImportClient() { super("batch-import", "BATCH"); } }
    @Component public static class ErpConnectorClient extends BaseClientAdapter { public ErpConnectorClient() { super("erp-connector", "SERVER_TO_SERVER"); } }
    @Component public static class CrmConnectorClient extends BaseClientAdapter { public CrmConnectorClient() { super("crm-connector", "SERVER_TO_SERVER"); } }
    @Component public static class WebhookConsumerClient extends BaseClientAdapter { public WebhookConsumerClient() { super("webhook-consumer", "WEBHOOK"); } }
    @Component public static class KioskClient extends BaseClientAdapter { public KioskClient() { super("retail-kiosk", "KIOSK"); } }
}
