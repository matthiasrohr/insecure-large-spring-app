package com.example.appsecverificationtarget.inputvalidation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ReportLookupDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.tenant}")
    private String tenant;

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> statusCountsForTenant() {
        String sql = "select status, count(*) from customer_orders where tenant = '" + tenant + "' group by status order by status";
        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();
        return rows.stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("status", row[0]);
                    item.put("count", row[1]);
                    return item;
                })
                .toList();
    }
}
