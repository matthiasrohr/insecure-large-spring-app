#!/usr/bin/env python3
"""Generate deterministic high-volume input and expected groups for threat-merger tests."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "docs" / "security"

ROUTES = [
    "client-onboarding", "client-profile", "client-credential", "entitlements", "tenant-provisioning",
    "catalog", "product-availability", "order-intake", "order-tracking", "billing", "invoices", "payments",
    "partner-directory", "partner-settlement", "support-cases", "knowledge-base", "notifications", "workflows",
    "reporting", "analytics", "audit-trail", "compliance-evidence", "retention-policies", "integrations",
    "webhooks", "identity-lookup", "access-reviews", "operations-console", "capacity-planning", "release-management",
]
CLIENTS = ["mobile-ios", "mobile-android", "customer-spa", "admin-spa", "partner-portal", "support-desk",
           "reporting-cli", "batch-import", "erp-connector", "crm-connector", "webhook-consumer", "retail-kiosk"]

FAMILIES = [
    ("TM-SQLI-PORTFOLIO", "SQL_INJECTION", "CWE-89", "service_portfolios", "q", "EntityManager.createNativeQuery", 30, 0, set(range(1, 11))),
    ("TM-SQLI-CLIENTS", "SQL_INJECTION", "CWE-89", "api_clients", "clientQuery", "EntityManager.createNativeQuery", 20, 0, set()),
    ("TM-SSRF-INTEGRATIONS", "SSRF", "CWE-918", "integration_endpoints", "url", "RestTemplate.getForObject", 25, 0, set(range(11, 15))),
    ("TM-XXE-DOCUMENTS", "XXE", "CWE-611", "document_records", "xml", "DocumentBuilder.parse", 20, 0, set(range(15, 19))),
    ("TM-IDOR-WORKFLOWS", "IDOR", "CWE-639", "workflow_jobs", "workflowId", "JpaRepository.findById", 20, 0, set()),
    ("TM-PATH-STORAGE", "PATH_TRAVERSAL", "CWE-22", "runtime_documents", "name", "Files.readString", 15, 20, set(range(21, 23))),
    ("TM-CMD-TOOLING", "COMMAND_INJECTION", "CWE-78", "operations_host", "name", "Runtime.exec(sh -c)", 10, 18, set(range(19, 21))),
    ("TM-REDIRECT-PARTNER", "OPEN_REDIRECT", "CWE-601", "partner_navigation", "target", "ResponseEntity.location", 10, 22, set(range(23, 25))),
]


def service(number):
    return f"SVC-{number:02d}", f"/api/landscape/{ROUTES[number - 1]}"


def yaml_scalar(value):
    if isinstance(value, bool):
        return "true" if value else "false"
    if isinstance(value, int):
        return str(value)
    return json.dumps(value)


def write_yaml(instances, groups):
    lines = ["schema_version: 1", "purpose: \"Input fixture for testing threat merging, grouping, and control preservation.\"", "instances:"]
    for instance in instances:
        lines.append(f"  - id: {instance['id']}")
        for key in ("kind", "threat_group", "category", "cwe", "service", "route", "client", "asset", "source", "sink", "runtime_evidence"):
            lines.append(f"    {key}: {yaml_scalar(instance[key])}")
    (OUT / "threat-instance-matrix.yaml").write_text("\n".join(lines) + "\n", encoding="utf-8")

    lines = ["schema_version: 1", "expected_vulnerability_groups:"]
    for group in groups:
        lines.extend([
            f"  - id: {group['id']}",
            f"    category: {group['category']}",
            f"    cwe: {group['cwe']}",
            f"    asset: {group['asset']}",
            f"    expected_instances: {len(group['member_ids'])}",
            "    must_not_merge_with:",
        ])
        for other in group["must_not_merge_with"]:
            lines.append(f"      - {other}")
        lines.append("    member_ids:")
        for member_id in group["member_ids"]:
            lines.append(f"      - {member_id}")
    lines.extend(["controls:", "  expected_instances: 30", "  expected_merge_groups: 0", "  rule: \"Controls must not be merged into a vulnerability group.\""])
    (OUT / "expected-threat-groups.yaml").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    instances, groups = [], []
    for group_id, category, cwe, asset, source, sink, count, service_offset, runtime_numbers in FAMILIES:
        members = []
        for index in range(1, count + 1):
            number = ((index - 1 + service_offset) % 30) + 1
            service_code, route = service(number)
            instance_id = f"{group_id}-{index:03d}"
            members.append(instance_id)
            instances.append({
                "id": instance_id, "kind": "vulnerability", "threat_group": group_id, "category": category,
                "cwe": cwe, "service": service_code, "route": route, "client": CLIENTS[(index - 1) % len(CLIENTS)],
                "asset": asset, "source": source, "sink": sink, "runtime_evidence": number in runtime_numbers,
            })
        groups.append({"id": group_id, "category": category, "cwe": cwe, "asset": asset, "member_ids": members,
                       "must_not_merge_with": [other[0] for other in FAMILIES if other[0] != group_id and (other[1] == category or other[3] != asset)]})

    for number in range(1, 31):
        service_code, route = service(number)
        instances.append({
            "id": f"TM-CONTROL-{number:03d}", "kind": "control", "threat_group": None, "category": "ROLE_GUARD",
            "cwe": "CWE-862", "service": service_code, "route": route, "client": CLIENTS[(number - 1) % len(CLIENTS)],
            "asset": "service_portfolios", "source": "authenticated principal", "sink": "@PreAuthorize", "runtime_evidence": number >= 25,
        })

    fixture = {"schema_version": 1, "purpose": "Threat-merger boundary fixture", "instances": instances}
    (OUT / "threat-merger-input.json").write_text(json.dumps(fixture, indent=2) + "\n", encoding="utf-8")
    write_yaml(instances, groups)
    print(f"wrote {len(instances)} instances: {len([i for i in instances if i['kind'] == 'vulnerability'])} vulnerabilities, {len([i for i in instances if i['kind'] == 'control'])} controls, {len(groups)} expected groups")


if __name__ == "__main__":
    main()
