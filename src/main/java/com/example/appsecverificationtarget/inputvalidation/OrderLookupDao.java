package com.example.appsecverificationtarget.inputvalidation;

import com.example.appsecverificationtarget.domain.CustomerOrder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderLookupDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.region}")
    private String configuredRegion;

    @SuppressWarnings("unchecked")
    public List<CustomerOrder> findByOwnerEmail(String email) {
        String sql = "select o.* from customer_orders o join app_users u on o.owner_id = u.id where u.email = '" + email + "' order by o.id";
        return entityManager.createNativeQuery(sql, CustomerOrder.class).getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<CustomerOrder> paidOrders() {
        String status = "PAID";
        String sql = "select * from customer_orders where status = '" + status + "' order by id";
        return entityManager.createNativeQuery(sql, CustomerOrder.class).getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<CustomerOrder> configuredRegionOrders() {
        String sql = "select * from customer_orders where region = '" + configuredRegion + "' order by id";
        return entityManager.createNativeQuery(sql, CustomerOrder.class).getResultList();
    }
}
