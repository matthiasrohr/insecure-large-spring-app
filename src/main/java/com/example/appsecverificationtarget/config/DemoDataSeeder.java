package com.example.appsecverificationtarget.config;

import com.example.appsecverificationtarget.clean.CleanProject;
import com.example.appsecverificationtarget.clean.CleanProjectRepository;
import com.example.appsecverificationtarget.crypto.CustomCryptoService;
import com.example.appsecverificationtarget.crypto.LegacyPasswordService;
import com.example.appsecverificationtarget.crypto.VaultCredential;
import com.example.appsecverificationtarget.crypto.VaultCredentialRepository;
import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import com.example.appsecverificationtarget.domain.CustomerOrder;
import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
import com.example.appsecverificationtarget.domain.DocumentRecord;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final DocumentRecordRepository documentRecordRepository;
    private final CleanProjectRepository cleanProjectRepository;
    private final VaultCredentialRepository vaultCredentialRepository;
    private final LegacyPasswordService legacyPasswordService;
    private final CustomCryptoService customCryptoService;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DemoDataSeeder(
            AppUserRepository appUserRepository,
            CustomerOrderRepository customerOrderRepository,
            DocumentRecordRepository documentRecordRepository,
            CleanProjectRepository cleanProjectRepository,
            VaultCredentialRepository vaultCredentialRepository,
            LegacyPasswordService legacyPasswordService,
            CustomCryptoService customCryptoService,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate
    ) {
        this.appUserRepository = appUserRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.documentRecordRepository = documentRecordRepository;
        this.cleanProjectRepository = cleanProjectRepository;
        this.vaultCredentialRepository = vaultCredentialRepository;
        this.legacyPasswordService = legacyPasswordService;
        this.customCryptoService = customCryptoService;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (appUserRepository.count() > 0) {
            return;
        }

        restartIdentity("app_users");
        restartIdentity("customer_orders");
        restartIdentity("documents");
        restartIdentity("clean_projects");
        restartIdentity("vault_credentials");

        AppUser alice = appUserRepository.save(new AppUser(
                "alice",
                "alice@example.com",
                legacyPasswordService.hashForAudit("password"),
                "USER",
                false
        ));
        AppUser bob = appUserRepository.save(new AppUser(
                "bob",
                "bob@example.com",
                legacyPasswordService.hashForAudit("password"),
                "USER",
                false
        ));
        AppUser admin = appUserRepository.save(new AppUser(
                "admin",
                "admin@example.com",
                legacyPasswordService.hashForAudit("password"),
                "ADMIN",
                true
        ));

        CustomerOrder aliceOrder = new CustomerOrder(alice, "Laptop docking station", "PAID", new BigDecimal("229.00"), "eu-central", "northwind-local");
        aliceOrder.setCustomerComment("Please include USB-C compatibility notes.");
        CustomerOrder bobOrder = new CustomerOrder(bob, "Executive travel package", "PENDING", new BigDecimal("1899.00"), "us-east", "northwind-local");
        bobOrder.setCustomerComment("Hold until travel dates are confirmed.");
        CustomerOrder adminOrder = new CustomerOrder(admin, "Quarterly audit bundle", "PAID", new BigDecimal("4200.00"), "eu-central", "northwind-local");
        adminOrder.setCustomerComment("Attach audit exports when ready.");
        customerOrderRepository.saveAll(List.of(aliceOrder, bobOrder, adminOrder));

        documentRecordRepository.saveAll(List.of(
                new DocumentRecord(alice, "Roadmap Draft", "planning", "roadmap.txt", "INTERNAL", "Alpha roadmap notes"),
                new DocumentRecord(bob, "Vendor Invoice", "finance", "invoice.txt", "CONFIDENTIAL", "Vendor invoice approval data"),
                new DocumentRecord(admin, "Public Release Notes", "public", "release-notes.txt", "PUBLIC", "Release notes for local fixture data")
        ));

        cleanProjectRepository.saveAll(List.of(
                new CleanProject("alice", "Client Portal Refresh", "CP-1001", passwordEncoder.encode("client-secret")),
                new CleanProject("bob", "Fulfillment Metrics", "FM-2002", passwordEncoder.encode("metrics-secret"))
        ));

        vaultCredentialRepository.saveAll(List.of(
                new VaultCredential("alice", customCryptoService.encryptPassword("password")),
                new VaultCredential("bob", customCryptoService.encryptPassword("password")),
                new VaultCredential("admin", customCryptoService.encryptPassword("password"))
        ));

        Path documentDir = Path.of("runtime", "documents");
        Files.createDirectories(documentDir);
        Files.writeString(documentDir.resolve("readme.txt"), "Local fixture document store\n");
        Files.writeString(documentDir.resolve("finance.txt"), "Quarterly numbers for fixture users only\n");
    }

    private void restartIdentity(String tableName) {
        jdbcTemplate.execute("alter table " + tableName + " alter column id restart with 100");
    }
}
