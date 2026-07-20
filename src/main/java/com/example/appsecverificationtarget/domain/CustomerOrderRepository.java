package com.example.appsecverificationtarget.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByOwnerIdOrderById(Long ownerId);

    List<CustomerOrder> findByOwnerUsernameOrderById(String username);
}
