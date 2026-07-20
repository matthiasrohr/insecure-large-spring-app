package com.example.appsecverificationtarget.landscape;

import com.example.appsecverificationtarget.landscape.persistence.LandscapePersistence.ServicePortfolioRepository;

import java.util.LinkedHashMap;
import java.util.Map;

abstract class AbstractLandscapeService implements LandscapeService {
    private final String serviceCode;
    private final String capability;
    private final String exposure;
    private final RoleCode ownerRole;
    private final ServicePortfolioRepository servicePortfolioRepository;

    protected AbstractLandscapeService(String serviceCode, String capability, String exposure, RoleCode ownerRole,
                                       ServicePortfolioRepository servicePortfolioRepository) {
        this.serviceCode = serviceCode;
        this.capability = capability;
        this.exposure = exposure;
        this.ownerRole = ownerRole;
        this.servicePortfolioRepository = servicePortfolioRepository;
    }

    @Override
    public String serviceCode() {
        return serviceCode;
    }

    @Override
    public Map<String, Object> execute() {
        var portfolio = servicePortfolioRepository.findByServiceCode(serviceCode).orElse(null);
        String status = portfolio == null ? "NOT_SEEDED" : portfolio.getLifecycleStatus();
        long invocationCount = 0;
        if (portfolio != null) {
            portfolio.recordInvocation();
            servicePortfolioRepository.save(portfolio);
            invocationCount = portfolio.getInvocationCount();
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("serviceCode", serviceCode);
        response.put("capability", capability);
        response.put("exposure", exposure);
        response.put("ownerRole", ownerRole.name());
        response.put("lifecycleStatus", status);
        response.put("invocationCount", invocationCount);
        return response;
    }
}
