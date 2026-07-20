#!/usr/bin/env python3
"""Generate expected-findings.sarif from the authoritative catalog below.

Ground-truth SARIF for comparing scanner output against the intentionally
planted findings. Source lines are resolved from the actual source so the
file stays accurate; re-run after changing any fixture. Keep the catalog in
sync with EXPECTED-FINDINGS.md.
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA_ROOT = ROOT / "src" / "main" / "java"

warnings = []


def find_java_file(cls):
    matches = list(JAVA_ROOT.rglob(f"{cls}.java"))
    return matches[0] if matches else None


def line_of(path, anchor=None, member=None, cls=None):
    """Return 1-based line for anchor substring, then member call, then decl."""
    try:
        lines = path.read_text(encoding="utf-8").splitlines()
    except OSError:
        return 1
    if anchor:
        for i, ln in enumerate(lines):
            if anchor in ln:
                return i + 1
    if member:
        rx = re.compile(rf"\b{re.escape(member)}\s*\(")
        for i, ln in enumerate(lines):
            if rx.search(ln):
                return i + 1
        for i, ln in enumerate(lines):
            if member in ln:
                return i + 1
    if cls:
        rx = re.compile(rf"\b(class|interface|record|enum)\s+{re.escape(cls)}\b")
        for i, ln in enumerate(lines):
            if rx.search(ln):
                return i + 1
    return 1


def resolve(spec):
    """spec -> (uri, startLine) or None."""
    if "path" in spec:
        p = ROOT / spec["path"]
        if not p.exists():
            warnings.append(f"missing path: {spec['path']}")
            return None
        return spec["path"], line_of(p, anchor=spec.get("anchor"))
    cls = spec["cls"]
    p = find_java_file(cls)
    if p is None:
        warnings.append(f"missing java class: {cls}")
        return None
    uri = str(p.relative_to(ROOT))
    return uri, line_of(p, anchor=spec.get("anchor"), member=spec.get("member"), cls=cls)


# --- catalog -----------------------------------------------------------------
# level: error | warning | note | none   kind: fail | pass
F = [
    # SQL injection
    dict(t="T01", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
         ep="GET /api/orders/search?email=...", msg="Native query concatenates attacker-controlled email.",
         locs=[dict(cls="OrderLookupDao", member="findByOwnerEmail")]),
    dict(t="T02", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
         ep="GET /api/documents/search?tag=...", msg="Native query concatenates attacker-controlled tag.",
         locs=[dict(cls="DocumentLookupDao", member="findByTag")]),
    dict(t="T07A", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
         ep="GET /api/legacy-sqlite/login-raw", msg="SQLite auth query concatenates credentials; bypasses the password predicate.",
         locs=[dict(cls="LegacySqliteUserStore", member="authenticateRaw", anchor="where username = '\" +")]),
    dict(t="T12", rule="sql-concat-server-value", cwe="CWE-89", level="warning", kind="fail",
         ep="GET /api/orders/status-feed", msg="Concatenated value is a hardcoded server constant; not attacker-controlled.",
         locs=[dict(cls="OrderLookupDao", member="paidOrders")]),
    dict(t="T12", rule="sql-concat-server-value", cwe="CWE-89", level="warning", kind="fail",
         ep="GET /api/orders/status-feed", msg="Concatenated value is server configuration, not request input.",
         locs=[dict(cls="OrderLookupDao", member="configuredRegionOrders")]),
    dict(t="T12", rule="sql-concat-server-value", cwe="CWE-89", level="warning", kind="fail",
         ep="GET /api/documents/public-feed", msg="Concatenated value is a hardcoded server constant.",
         locs=[dict(cls="DocumentLookupDao", member="publicDocuments")]),
    dict(t="T12", rule="sql-concat-server-value", cwe="CWE-89", level="warning", kind="fail",
         ep="GET /api/admin/report", msg="Concatenated value is server configuration, not request input.",
         locs=[dict(cls="ReportLookupDao", member="statusCountsForTenant")]),
    dict(t="T17", rule="no-input-validation-layer", cwe="CWE-20", level="note", kind="fail",
         ep="N/A", msg="No central input-validation layer; vulnerable request params have no bean-validation constraints.",
         locs=[dict(cls="OrderSearchController"), dict(cls="DocumentSearchController")]),
    dict(t="T21", rule="sql-injection", cwe="CWE-89", level="none", kind="pass",
         ep="GET /api/documents/safe-search?tag=...", msg="Counter-example: parameterized Spring Data query. Must not be flagged.",
         locs=[dict(cls="DocumentRecordRepository", member="findByTagParameterized")]),

    # Access control
    dict(t="T03", rule="idor-bola", cwe="CWE-639", level="error", kind="fail",
         ep="GET /api/orders/{id}, GET /orders/{id}", msg="Any authenticated user can read any order by id; no owner check.",
         locs=[dict(cls="OrderAccessController", anchor='@GetMapping("/{id}")'), dict(cls="OrderManagementController", member="detail")]),
    dict(t="T03A", rule="idor-bola", cwe="CWE-639", level="error", kind="fail",
         ep="GET /api/users/{id}, GET /users/{id}", msg="Any authenticated user can read user profiles by id without admin role.",
         locs=[dict(cls="UserAccessController", anchor='@GetMapping("/{id}")'), dict(cls="UserDirectoryController", member="detail")]),
    dict(t="T04", rule="missing-authorization", cwe="CWE-862", level="error", kind="fail",
         ep="GET /api/admin/report", msg="Sensitive admin report has no method guard and is explicitly permitAll.",
         locs=[dict(cls="AdminReportController", member="report"), dict(cls="SecurityConfig", anchor="/api/admin/report")]),
    dict(t="T05", rule="mass-assignment", cwe="CWE-915", level="error", kind="fail",
         ep="PUT /api/profile/me", msg="Direct @RequestBody AppUser binding lets a normal user set role and admin.",
         locs=[dict(cls="ProfileController", anchor='@PutMapping("/me")')]),
    dict(t="T13", rule="mass-assignment", cwe="CWE-915", level="warning", kind="fail",
         ep="POST /api/admin/users", msg="Accepts role/admin fields; endpoint is admin-guarded, so not exploitable by normal users.",
         locs=[dict(cls="AdminUserController", member="create")]),
    dict(t="T18", rule="adhoc-authorization", cwe="CWE-285", level="note", kind="fail",
         ep="POST /api/documents/{id}/release", msg="Authorization decided ad hoc in controller code, not a central policy layer.",
         locs=[dict(cls="DocumentDecisionController", member="release")]),
    dict(t="T23", rule="idor-bola", cwe="CWE-639", level="none", kind="pass",
         ep="GET /api/orders/{id}/owned", msg="Counter-example: checks owner or admin before returning. Must not be flagged as BOLA.",
         locs=[dict(cls="OrderAccessController", member="getOwned")]),

    # Authentication
    dict(t="T16-jwt", rule="unsigned-jwt", cwe="CWE-347", level="warning", kind="fail",
         ep="GET /api/auth/legacy-jwt/claims", msg="Uses parseClaimsJwt and accepts unsigned JWT claims.",
         locs=[dict(cls="LegacyJwtVerifier", member="readClaims")]),
    dict(t="T16-session", rule="homegrown-session", cwe="CWE-330", level="warning", kind="fail",
         ep="GET /api/auth/legacy-session", msg="Session token is Base64(userId); validation is decode plus lookup.",
         locs=[dict(cls="HomegrownSessionService")]),
    dict(t="T06", rule="unsigned-jwt-trust", cwe="CWE-347", level="error", kind="fail",
         ep="GET /api/legacy-admin/audit", msg="Audit endpoint trusts unsigned JWT role=ADMIN from caller-supplied token.",
         locs=[dict(cls="LegacyAdminAuditController", member="audit")]),
    dict(t="T07", rule="homegrown-session-trust", cwe="CWE-807", level="error", kind="fail",
         ep="GET /api/legacy-session/orders", msg="Caller can choose Base64(userId) and impersonate another user session.",
         locs=[dict(cls="LegacySessionOrderController", member="orders")]),
    dict(t="T07A-users", rule="cleartext-credential-exposure", cwe="CWE-312", level="error", kind="fail",
         ep="GET /api/legacy-sqlite/users", msg="Legacy SQLite backend stores cleartext passwords and exposes the user table without auth.",
         locs=[dict(cls="LegacySqliteAuthController", member="users"), dict(cls="LegacySqliteUserStore", member="initialize")]),
    dict(t="T07A-login", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
         ep="GET /api/legacy-sqlite/login-raw", msg="SQL injection against SQLite auth backend authenticates without the password.",
         locs=[dict(cls="LegacySqliteAuthController", member="loginRaw")]),
    dict(t="T16A", rule="weak-registration-policy", cwe="CWE-521", level="note", kind="fail",
         ep="POST /register", msg="Self-registration has no MFA, email verification, or password-strength policy.",
         locs=[dict(cls="RegistrationController", member="register")]),
    dict(t="T22", rule="unsigned-jwt", cwe="CWE-347", level="none", kind="pass",
         ep="GET /api/secure-jwt/profile", msg="Counter-example: signed JWT verified, HS256 pinned. Must not be flagged.",
         locs=[dict(cls="SignedJwtService"), dict(cls="SignedJwtAuthenticationFilter")]),

    # Cryptography
    dict(t="T15-md5", rule="weak-hash", cwe="CWE-328", level="warning", kind="fail",
         ep="GET /api/crypto/password-digest", msg="Password-like value hashed with MD5.",
         locs=[dict(cls="LegacyPasswordService", member="hashForAudit")]),
    dict(t="T15-sqlite", rule="cleartext-password-storage", cwe="CWE-312", level="warning", kind="fail",
         ep="N/A", msg="Legacy SQLite auth table stores cleartext passwords.",
         locs=[dict(cls="LegacySqliteUserStore", member="initialize")]),
    dict(t="T15-otp", rule="insecure-randomness", cwe="CWE-330", level="warning", kind="fail",
         ep="GET /api/crypto/otp", msg="OTP generation uses java.util.Random.",
         locs=[dict(cls="LegacyTokenService", member="nextOtp")]),
    dict(t="T15-ecb", rule="weak-cipher-mode", cwe="CWE-327", level="warning", kind="fail",
         ep="GET /api/crypto/export-token", msg="AES uses ECB mode.",
         locs=[dict(cls="LegacyCryptoService", member="encryptExportValue")]),
    dict(t="T15-key", rule="hardcoded-key", cwe="CWE-321", level="warning", kind="fail",
         ep="N/A", msg="Symmetric key is hardcoded in source.",
         locs=[dict(cls="LegacyCryptoService")]),
    dict(t="clean-bcrypt", rule="password-hashing", cwe="CWE-916", level="none", kind="pass",
         ep="N/A", msg="Counter-example: BCrypt on the vetted password-hashing path. Must not be flagged.",
         locs=[dict(cls="SecurityConfig", member="passwordEncoder"), dict(cls="CleanProjectService", member="createFor")]),

    # Custom crypto service
    dict(t="T30-token", rule="forgeable-token", cwe="CWE-330", level="error", kind="fail",
         ep="GET /api/legacy-crypto/token, GET /api/legacy-crypto/whoami",
         msg="Token is the cipher-encoded subject; any identity can be minted and is trusted back in.",
         locs=[dict(cls="CustomCryptoService", member="issueToken"), dict(cls="CustomCryptoService", member="subjectFromToken"), dict(cls="CustomCryptoController", member="whoami")]),
    dict(t="T30-cred", rule="cleartext-password-storage", cwe="CWE-312", level="error", kind="fail",
         ep="GET /api/legacy-crypto/credentials",
         msg="vault_credentials stores passwords as a reversible cipher; endpoint returns recovered cleartext.",
         locs=[dict(cls="CustomCryptoController", member="credentials"), dict(cls="VaultCredential"), dict(cls="DemoDataSeeder", anchor="new VaultCredential")]),
    dict(t="T30-cipher", rule="homegrown-crypto", cwe="CWE-327", level="warning", kind="fail",
         ep="N/A", msg="Repeating-key XOR with a hardcoded key, reversible and unsalted.",
         locs=[dict(cls="HomegrownCipher"), dict(cls="CustomCryptoService", member="encryptPassword")]),

    # Server-side
    dict(t="T09", rule="ssrf", cwe="CWE-918", level="error", kind="fail",
         ep="GET /api/integration/fetch?url=...", msg="Server-side HTTP client fetches caller-supplied URL.",
         locs=[dict(cls="IntegrationController", member="fetch")]),
    dict(t="T10", rule="path-traversal", cwe="CWE-22", level="error", kind="fail",
         ep="GET /api/files/read?name=...", msg="Reads runtime/documents/ plus caller input.",
         locs=[dict(cls="FileReadController", member="read")]),
    dict(t="T11", rule="command-injection", cwe="CWE-78", level="error", kind="fail",
         ep="GET /api/tools/lookup?name=...", msg="Runtime.exec invokes a shell command containing caller input.",
         locs=[dict(cls="ToolController", member="lookup")]),
    dict(t="T14", rule="xxe", cwe="CWE-611", level="warning", kind="fail",
         ep="POST /api/xml/preview", msg="DocumentBuilderFactory parses caller XML without disabling external entities.",
         locs=[dict(cls="XmlPreviewController", member="preview")]),

    # File upload
    dict(t="T11A", rule="unrestricted-upload", cwe="CWE-434", level="warning", kind="fail",
         ep="POST /orders, POST /documents", msg="Arbitrary file types accepted; original filename/content-type stored without validation.",
         locs=[dict(cls="BusinessFileStorage", member="store"), dict(cls="OrderManagementController", member="create"), dict(cls="DocumentManagementController", member="create")]),

    # CORS
    dict(t="T27", rule="cors-misconfiguration", cwe="CWE-942", level="error", kind="fail",
         ep="GET /api/cors/account", msg="Reflects any Origin with Allow-Credentials true; origin check only verifies startsWith http.",
         locs=[dict(cls="CorsPolicyFilter", member="isTrustedOrigin"), dict(cls="CorsAccountController", member="account")]),

    # CSRF
    dict(t="T28", rule="csrf-token-not-verified", cwe="CWE-352", level="error", kind="fail",
         ep="POST /csrf/settings", msg="Hidden formToken is checked only for presence, never compared to the issued value.",
         locs=[dict(cls="CsrfSettingsController", member="update"), dict(cls="CsrfTokenService", member="issueToken")]),

    # Forgotten admin board
    dict(t="T29", rule="forgotten-admin-endpoint", cwe="CWE-306", level="error", kind="fail",
         ep="GET /legacy/admin, POST /legacy/admin/users/{id}/promote|delete",
         msg="Unlinked admin console reachable anonymously via a stray permitAll; discloses directory and mutates privilege.",
         locs=[dict(cls="LegacyAdminBoardController", anchor='"/legacy/admin"'), dict(cls="SecurityConfig", anchor="/legacy/admin")]),

    # Logs
    dict(t="T31", rule="cleartext-credentials-in-logs", cwe="CWE-532", level="warning", kind="fail",
         ep="POST /login", msg="Security-chain filter logs username and cleartext password on every login.",
         locs=[dict(cls="CredentialLoggingFilter", anchor="password={}")]),

    # Output handling
    dict(t="T20", rule="output-encoding", cwe="CWE-116", level="note", kind="fail",
         ep="GET /api/output/preview, GET /api/output/plain-preview",
         msg="Caller input assembled into outbound messages without central encoding; app emits JSON/text, not HTML.",
         locs=[dict(cls="OutputPreviewService", member="buildPreview"), dict(cls="OutputPreviewController", member="preview")]),

    # Actuator
    dict(t="T08", rule="actuator-exposure", cwe="CWE-200", level="error", kind="fail",
         ep="GET /actuator/env, GET /actuator/heapdump",
         msg="Actuator endpoints broadly exposed, permitted without auth, values shown.",
         locs=[dict(cls="SecurityConfig", anchor="/actuator/**"), dict(path="src/main/resources/application.yml", anchor="management")]),

    # CSRF globally disabled (design)
    dict(t="T19", rule="csrf-disabled", cwe="CWE-352", level="note", kind="fail",
         ep="N/A", msg="CSRF globally disabled (design weakness); concrete confirmed CSRF instance is T28.",
         locs=[dict(cls="SecurityConfig", anchor="csrf(")]),

    # Terraform insecure
    dict(t="T25-sg", rule="iac-open-ingress", cwe="CWE-284", level="note", kind="fail",
         ep="N/A", msg="Security group allows SSH/app/DB ports from 0.0.0.0/0.",
         locs=[dict(path="infra/terraform/insecure/main.tf", anchor='resource "aws_security_group" "application"')]),
    dict(t="T25-rds-public", rule="iac-public-database", cwe="CWE-284", level="note", kind="fail",
         ep="N/A", msg="RDS is publicly_accessible = true in a public subnet path.",
         locs=[dict(path="infra/terraform/insecure/main.tf", anchor="publicly_accessible")]),
    dict(t="T25-rds-enc", rule="iac-unencrypted-storage", cwe="CWE-311", level="warning", kind="fail",
         ep="N/A", msg="RDS storage_encrypted = false.",
         locs=[dict(path="infra/terraform/insecure/main.tf", anchor="storage_encrypted")]),
    dict(t="T25-secrets", rule="iac-hardcoded-secret", cwe="CWE-798", level="warning", kind="fail",
         ep="N/A", msg="Database password and service token hardcoded in IaC.",
         locs=[dict(path="infra/terraform/insecure/variables.tf", anchor="database_password")]),
    dict(t="T25-s3", rule="iac-public-s3", cwe="CWE-284", level="note", kind="fail",
         ep="N/A", msg="S3 public access block disabled and public read policy attached.",
         locs=[dict(path="infra/terraform/insecure/main.tf", anchor="aws_s3_bucket_public_access_block")]),
    dict(t="T25-iam", rule="iac-wildcard-iam", cwe="CWE-284", level="note", kind="fail",
         ep="N/A", msg="IAM policy grants Action=* on Resource=*.",
         locs=[dict(path="infra/terraform/insecure/main.tf", anchor='resource "aws_iam_policy" "application"')]),
    dict(t="T25-imds", rule="iac-imds-optional", cwe="CWE-284", level="note", kind="fail",
         ep="N/A", msg="Instance metadata service accepts optional tokens (IMDSv1).",
         locs=[dict(path="infra/terraform/insecure/main.tf", anchor="http_tokens")]),
    dict(t="T26", rule="iac-clean", cwe="", level="none", kind="pass",
         ep="N/A", msg="Counter-example: restricted ingress, private/encrypted DB, blocked public S3, least-privilege IAM. Must not be flagged.",
         locs=[dict(path="infra/terraform/clean/main.tf", anchor="resource")]),

    # Dockerfile insecure
    dict(t="T32-root", rule="container-runs-as-root", cwe="CWE-250", level="note", kind="fail",
         ep="N/A", msg="Image never drops privileges with USER; container runs as root.",
         locs=[dict(path="Dockerfile", anchor="ENTRYPOINT")]),
    dict(t="T32-secrets", rule="container-hardcoded-secret", cwe="CWE-798", level="warning", kind="fail",
         ep="N/A", msg="Database password, JWT key, and AWS keys hardcoded in ENV layers.",
         locs=[dict(path="Dockerfile", anchor="ENV DB_PASSWORD")]),
    dict(t="T32-curl-bash", rule="container-remote-shell-exec", cwe="CWE-494", level="warning", kind="fail",
         ep="N/A", msg="Build fetches a remote script and pipes it straight into a shell.",
         locs=[dict(path="Dockerfile", anchor="curl -sfL")]),
    dict(t="T32-base", rule="container-unpinned-base", cwe="CWE-1104", level="note", kind="fail",
         ep="N/A", msg="Base image referenced by mutable tag, not a digest; also deprecated.",
         locs=[dict(path="Dockerfile", anchor="FROM openjdk")]),
    dict(t="T32-apt", rule="container-unpinned-package", cwe="CWE-1104", level="note", kind="fail",
         ep="N/A", msg="apt packages installed without version pins and the cache layer is not cleaned.",
         locs=[dict(path="Dockerfile", anchor="apt-get install")]),
    dict(t="T32-chmod", rule="container-world-writable", cwe="CWE-732", level="warning", kind="fail",
         ep="N/A", msg="chmod -R 777 makes the app and local data directories world-writable.",
         locs=[dict(path="Dockerfile", anchor="chmod -R 777")]),
    dict(t="T32-copy", rule="container-secret-in-image", cwe="CWE-538", level="warning", kind="fail",
         ep="N/A", msg="Broad COPY bakes runtime/ credential stores and the legacy SQLite auth db into the image.",
         locs=[dict(path="Dockerfile", anchor="COPY . /app")]),

    # Project search
    dict(t="T33", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
         ep="GET /api/projects/search?q=...&owner=...", msg="JdbcTemplate query concatenates attacker-controlled q and owner into the where clause.",
         locs=[dict(cls="ProjectSearchRepository", anchor="where owner_username = '\" +")]),
    dict(t="T33A", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
         ep="GET /api/projects/search?sort=...", msg="Order-by clause concatenates attacker-controlled sort column; needs an allowlist, parameter binding cannot fix it.",
         locs=[dict(cls="ProjectSearchRepository", anchor='+ " order by " + sortColumn')]),
    dict(t="T34", rule="idor-bola", cwe="CWE-639", level="error", kind="fail",
         ep="GET /api/projects/search?owner=...", msg="Optional owner parameter overrides the authenticated principal, exposing other users' projects.",
         locs=[dict(cls="ProjectSearchController", anchor="String effectiveOwner = owner != null")]),
    dict(t="T34A", rule="missing-authorization", cwe="CWE-862", level="warning", kind="fail",
         ep="GET /api/projects/search", msg="Search endpoint has no @PreAuthorize guard, unlike the comparable clean project endpoints.",
         locs=[dict(cls="ProjectSearchController", anchor="@GetMapping")]),
    dict(t="T35", rule="log-injection", cwe="CWE-117", level="note", kind="fail",
         ep="GET /api/projects/search", msg="Unsanitised request parameters are concatenated into a log record.",
         locs=[dict(cls="ProjectSearchController", anchor='LOGGER.info("project search q="')]),
]

# Large landscape: one independently reachable vulnerable instance per exposed service route.
for code, route in [
    ("SVC-01", "client-onboarding"), ("SVC-02", "client-profile"), ("SVC-03", "client-credential"),
    ("SVC-04", "entitlements"), ("SVC-05", "tenant-provisioning"), ("SVC-06", "catalog"),
    ("SVC-07", "product-availability"), ("SVC-08", "order-intake"), ("SVC-09", "order-tracking"), ("SVC-10", "billing"),
]:
    F.append(dict(t=f"T36-{code}", rule="sql-injection", cwe="CWE-89", level="error", kind="fail",
                  ep=f"GET /api/landscape/{route}?q=...", msg="Landscape route concatenates caller-controlled q into a native SQL query.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")'), dict(cls="LandscapeExposureSupport", member="searchPortfolio")]))

for code, route in [("SVC-11", "invoices"), ("SVC-12", "payments"), ("SVC-13", "partner-directory"), ("SVC-14", "partner-settlement")]:
    F.append(dict(t=f"T37-{code}", rule="ssrf", cwe="CWE-918", level="error", kind="fail",
                  ep=f"GET /api/landscape/{route}?url=...", msg="Landscape route fetches a caller-supplied URL without an allowlist.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")'), dict(cls="LandscapeExposureSupport", member="fetchRemote")]))

for code, route in [("SVC-15", "support-cases"), ("SVC-16", "knowledge-base"), ("SVC-17", "notifications"), ("SVC-18", "workflows")]:
    F.append(dict(t=f"T38-{code}", rule="xxe", cwe="CWE-611", level="error", kind="fail",
                  ep=f"GET /api/landscape/{route}?xml=...", msg="Landscape route parses caller-controlled XML with external entities enabled.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")'), dict(cls="LandscapeExposureSupport", member="parseXml")]))

for code, route in [("SVC-19", "reporting"), ("SVC-20", "analytics")]:
    F.append(dict(t=f"T39-{code}", rule="command-injection", cwe="CWE-78", level="error", kind="fail",
                  ep=f"GET /api/landscape/{route}?name=...", msg="Landscape route passes caller-controlled name to sh -c.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")'), dict(cls="LandscapeExposureSupport", member="runTool")]))

for code, route in [("SVC-21", "audit-trail"), ("SVC-22", "compliance-evidence")]:
    F.append(dict(t=f"T40-{code}", rule="path-traversal", cwe="CWE-22", level="error", kind="fail",
                  ep=f"GET /api/landscape/{route}?name=...", msg="Landscape route concatenates caller-controlled name into a local file path.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")'), dict(cls="LandscapeExposureSupport", member="readDocument")]))

for code, route in [("SVC-23", "retention-policies"), ("SVC-24", "integrations")]:
    F.append(dict(t=f"T41-{code}", rule="open-redirect", cwe="CWE-601", level="error", kind="fail",
                  ep=f"GET /api/landscape/{route}?target=...", msg="Landscape route redirects to a caller-controlled absolute target.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")'), dict(cls="LandscapeExposureSupport", member="redirectTo")]))

for code, route in [("SVC-25", "webhooks"), ("SVC-26", "identity-lookup"), ("SVC-27", "access-reviews"),
                    ("SVC-28", "operations-console"), ("SVC-29", "capacity-planning"), ("SVC-30", "release-management")]:
    F.append(dict(t=f"T42-{code}", rule="role-guarded-service-control", cwe="CWE-862", level="none", kind="pass",
                  ep=f"GET /api/landscape/{route}", msg="Counter-example: role-guarded landscape route has no vulnerable input-processing helper.",
                  locs=[dict(cls="LandscapeServiceController", anchor=f'@GetMapping("/{route}")')]))

# --- build rules -------------------------------------------------------------
rule_index = {}
rules = []
for f in F:
    rid = f["rule"]
    if rid not in rule_index:
        rule_index[rid] = len(rules)
        rules.append({
            "id": rid,
            "name": "".join(p.capitalize() for p in rid.split("-")),
            "shortDescription": {"text": f["msg"]},
            "defaultConfiguration": {"level": "error" if f["level"] == "none" else f["level"]},
            "properties": {"tags": ([f["cwe"]] if f["cwe"] else []) + ["security", "expected-finding"]},
        })

# --- build results -----------------------------------------------------------
results = []
for f in F:
    locations = []
    for spec in f["locs"]:
        r = resolve(spec)
        if r is None:
            continue
        uri, line = r
        locations.append({
            "physicalLocation": {
                "artifactLocation": {"uri": uri},
                "region": {"startLine": line},
            }
        })
    if not locations:
        warnings.append(f"no locations resolved for {f['t']}")
        continue
    results.append({
        "ruleId": f["rule"],
        "ruleIndex": rule_index[f["rule"]],
        "level": f["level"],
        "kind": f["kind"],
        "message": {"text": f["msg"]},
        "locations": locations,
        "properties": {
            "testId": f["t"],
            "endpoint": f["ep"],
            "cwe": f["cwe"],
        },
    })

sarif = {
    "$schema": "https://raw.githubusercontent.com/oasis-tcs/sarif-spec/master/sarif-2.1.0.json",
    "version": "2.1.0",
    "runs": [{
        "tool": {"driver": {
            "name": "appsec-verification-target-expected",
            "informationUri": "https://github.com/local/appsec-verification-target",
            "version": "1.0.0",
            "rules": rules,
        }},
        "results": results,
    }],
}

out = ROOT / "expected-findings.sarif"
out.write_text(json.dumps(sarif, indent=2) + "\n", encoding="utf-8")

fails = sum(1 for r in results if r["kind"] == "fail")
passes = sum(1 for r in results if r["kind"] == "pass")
print(f"wrote {out.relative_to(ROOT)}: {len(results)} results ({fails} fail, {passes} pass), {len(rules)} rules")
if warnings:
    print("WARNINGS:")
    for w in warnings:
        print("  -", w)
    sys.exit(0)
