package com.example.appsecverificationtarget.landscape;

import com.example.appsecverificationtarget.landscape.persistence.LandscapePersistence.ApiClient;
import com.example.appsecverificationtarget.landscape.persistence.LandscapePersistence.ApiClientRepository;
import com.example.appsecverificationtarget.landscape.persistence.LandscapePersistence.ServicePortfolio;
import com.example.appsecverificationtarget.landscape.persistence.LandscapePersistence.ServicePortfolioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Component
public class LandscapeOperations {
    private final ServicePortfolioRepository servicePortfolios;
    private final ApiClientRepository apiClients;

    public LandscapeOperations(ServicePortfolioRepository servicePortfolios, ApiClientRepository apiClients) {
        this.servicePortfolios = servicePortfolios;
        this.apiClients = apiClients;
    }

    public List<ServicePortfolio> services() {
        return servicePortfolios.findAll().stream().sorted(Comparator.comparing(ServicePortfolio::getServiceCode)).toList();
    }

    public List<ApiClient> clients() {
        return apiClients.findAll().stream().sorted(Comparator.comparing(ApiClient::getClientId)).toList();
    }

    @Transactional
    public ServicePortfolio changeServiceStatus(String serviceCode, String status) {
        ServicePortfolio service = servicePortfolios.findByServiceCode(serviceCode)
                .orElseThrow(() -> new IllegalArgumentException("Unknown service: " + serviceCode));
        service.changeLifecycleStatus(normalizeStatus(status));
        return service;
    }

    @Transactional
    public ApiClient registerClient(String clientId, String channel, String tenant, boolean trusted) {
        String normalizedId = required(clientId, "clientId");
        if (apiClients.findAll().stream().anyMatch(client -> client.getClientId().equalsIgnoreCase(normalizedId))) {
            throw new IllegalArgumentException("Client already exists: " + normalizedId);
        }
        return apiClients.save(new ApiClient(normalizedId, required(channel, "channel"), required(tenant, "tenant"), trusted));
    }

    @Transactional
    public ApiClient changeClientStatus(Long clientId, String status) {
        ApiClient client = apiClients.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Unknown client: " + clientId));
        client.changeStatus(normalizeStatus(status));
        return client;
    }

    private String normalizeStatus(String status) {
        String normalized = required(status, "status").toUpperCase();
        if (!List.of("ACTIVE", "SUSPENDED", "RETIRED").contains(normalized)) throw new IllegalArgumentException("Unsupported status: " + status);
        return normalized;
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
}
