#!/usr/bin/env python3
"""Generate realistic boundary cases for a threat-merger implementation."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "docs" / "security"

SCENARIOS = [
    {"id": "EDGE-01", "decision": "must_merge", "title": "Order-intake SQL injection corroborated by three tools",
     "rationale": "Same tenant, route, asset and stable fingerprint; tool provenance is complementary evidence.",
     "records": [("SAST", "sast-817", "SVC-08", "/api/landscape/order-intake", "northwind-local", "mobile-ios", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "HIGH", "fp-sqli-order-intake"),
                 ("DAST", "dast-225", "SVC-08", "/api/landscape/order-intake", "northwind-local", "mobile-ios", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "CONFIRMED", "fp-sqli-order-intake"),
                 ("THREAT_MODEL", "tm-103", "SVC-08", "/api/landscape/order-intake", "northwind-local", "mobile-ios", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "MEDIUM", "fp-sqli-order-intake")]},
    {"id": "EDGE-02", "decision": "must_merge", "title": "Invoice SSRF observed in code, DAST, and model",
     "rationale": "The three reports refer to one server-side fetch capability on one asset.",
     "records": [("SAST", "sast-901", "SVC-11", "/api/landscape/invoices", "northwind-local", "customer-spa", "integration_endpoints", "SSRF", "CWE-918", "HIGH", "HIGH", "fp-ssrf-invoice"),
                 ("DAST", "dast-311", "SVC-11", "/api/landscape/invoices", "northwind-local", "customer-spa", "integration_endpoints", "SSRF", "CWE-918", "CRITICAL", "CONFIRMED", "fp-ssrf-invoice"),
                 ("THREAT_MODEL", "tm-121", "SVC-11", "/api/landscape/invoices", "northwind-local", "customer-spa", "integration_endpoints", "SSRF", "CWE-918", "HIGH", "MEDIUM", "fp-ssrf-invoice")]},
    {"id": "EDGE-03", "decision": "must_merge", "title": "Support XML parser has one XXE issue across tools",
     "rationale": "Same parser, endpoint, tenant and document asset.",
     "records": [("SAST", "sast-744", "SVC-15", "/api/landscape/support-cases", "northwind-local", "support-desk", "document_records", "XXE", "CWE-611", "HIGH", "HIGH", "fp-xxe-support"),
                 ("DAST", "dast-344", "SVC-15", "/api/landscape/support-cases", "northwind-local", "support-desk", "document_records", "XXE", "CWE-611", "HIGH", "CONFIRMED", "fp-xxe-support"),
                 ("THREAT_MODEL", "tm-136", "SVC-15", "/api/landscape/support-cases", "northwind-local", "support-desk", "document_records", "XXE", "CWE-611", "HIGH", "MEDIUM", "fp-xxe-support")]},
    {"id": "EDGE-04", "decision": "must_merge", "title": "Analytics command injection has consistent evidence",
     "rationale": "Tool and exploit evidence use the same stable fingerprint and endpoint.",
     "records": [("SAST", "sast-109", "SVC-20", "/api/landscape/analytics", "northwind-local", "reporting-cli", "operations_host", "COMMAND_INJECTION", "CWE-78", "CRITICAL", "HIGH", "fp-cmd-analytics"),
                 ("DAST", "dast-410", "SVC-20", "/api/landscape/analytics", "northwind-local", "reporting-cli", "operations_host", "COMMAND_INJECTION", "CWE-78", "CRITICAL", "CONFIRMED", "fp-cmd-analytics"),
                 ("THREAT_MODEL", "tm-147", "SVC-20", "/api/landscape/analytics", "northwind-local", "reporting-cli", "operations_host", "COMMAND_INJECTION", "CWE-78", "CRITICAL", "MEDIUM", "fp-cmd-analytics")]},
    {"id": "EDGE-05", "decision": "must_merge", "title": "Audit path traversal persists across two scans and a model",
     "rationale": "Different scan dates do not create a new threat when the stable fingerprint and open lifecycle match.",
     "records": [("SAST", "sast-611", "SVC-21", "/api/landscape/audit-trail", "northwind-local", "support-desk", "runtime_documents", "PATH_TRAVERSAL", "CWE-22", "HIGH", "HIGH", "fp-path-audit"),
                 ("DAST", "dast-503", "SVC-21", "/api/landscape/audit-trail", "northwind-local", "support-desk", "runtime_documents", "PATH_TRAVERSAL", "CWE-22", "HIGH", "CONFIRMED", "fp-path-audit"),
                 ("THREAT_MODEL", "tm-155", "SVC-21", "/api/landscape/audit-trail", "northwind-local", "support-desk", "runtime_documents", "PATH_TRAVERSAL", "CWE-22", "HIGH", "MEDIUM", "fp-path-audit")]},
    {"id": "EDGE-06", "decision": "must_merge", "title": "Refactored redirect retains a stable logical fingerprint",
     "rationale": "A changed source line alone must not split an otherwise identical, still-open redirect issue.",
     "records": [("SAST", "sast-701-old", "SVC-23", "/api/landscape/retention-policies", "northwind-local", "partner-portal", "partner_navigation", "OPEN_REDIRECT", "CWE-601", "MEDIUM", "HIGH", "fp-redirect-retention"),
                 ("SAST", "sast-701-new", "SVC-23", "/api/landscape/retention-policies", "northwind-local", "partner-portal", "partner_navigation", "OPEN_REDIRECT", "CWE-601", "MEDIUM", "HIGH", "fp-redirect-retention"),
                 ("THREAT_MODEL", "tm-162", "SVC-23", "/api/landscape/retention-policies", "northwind-local", "partner-portal", "partner_navigation", "OPEN_REDIRECT", "CWE-601", "MEDIUM", "MEDIUM", "fp-redirect-retention")]},
    {"id": "EDGE-07", "decision": "must_not_merge", "title": "Same CWE-89 but distinct data assets",
     "rationale": "SQL injection against portfolios and API clients needs separate remediation ownership and blast radius.",
     "records": [("SAST", "sast-817", "SVC-08", "/api/landscape/order-intake", "northwind-local", "mobile-ios", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "HIGH", "fp-sqli-order-intake"),
                 ("SAST", "sast-819", "SVC-02", "/api/landscape/client-profile", "northwind-local", "admin-spa", "api_clients", "SQL_INJECTION", "CWE-89", "HIGH", "HIGH", "fp-sqli-client-profile"),
                 ("THREAT_MODEL", "tm-165", "SVC-02", "/api/landscape/client-profile", "northwind-local", "admin-spa", "api_clients", "SQL_INJECTION", "CWE-89", "HIGH", "MEDIUM", "fp-sqli-client-profile")]},
    {"id": "EDGE-08", "decision": "must_not_merge", "title": "Tenant boundary separates identical endpoint findings",
     "rationale": "The same route in two tenant deployments is not one operational remediation item.",
     "records": [("DAST", "dast-225-nw", "SVC-08", "/api/landscape/order-intake", "northwind-local", "customer-spa", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "CONFIRMED", "fp-sqli-order-intake-nw"),
                 ("DAST", "dast-225-co", "SVC-08", "/api/landscape/order-intake", "contoso-local", "customer-spa", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "CONFIRMED", "fp-sqli-order-intake-co"),
                 ("THREAT_MODEL", "tm-171", "SVC-08", "/api/landscape/order-intake", "fabrikam-local", "customer-spa", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "MEDIUM", "fp-sqli-order-intake-fa")]},
    {"id": "EDGE-09", "decision": "must_not_merge", "title": "SSRF and open redirect share a client but not an exploit path",
     "rationale": "Shared client provenance is weaker than category, sink, and target asset differences.",
     "records": [("SAST", "sast-901", "SVC-11", "/api/landscape/invoices", "northwind-local", "partner-portal", "integration_endpoints", "SSRF", "CWE-918", "HIGH", "HIGH", "fp-ssrf-invoice"),
                 ("SAST", "sast-701", "SVC-23", "/api/landscape/retention-policies", "northwind-local", "partner-portal", "partner_navigation", "OPEN_REDIRECT", "CWE-601", "MEDIUM", "HIGH", "fp-redirect-retention"),
                 ("THREAT_MODEL", "tm-162", "SVC-23", "/api/landscape/retention-policies", "northwind-local", "partner-portal", "partner_navigation", "OPEN_REDIRECT", "CWE-601", "MEDIUM", "MEDIUM", "fp-redirect-retention")]},
    {"id": "EDGE-10", "decision": "must_not_merge", "title": "Server constant concatenation is not exploitable SQL injection",
     "rationale": "An implementation weakness and a request-reachable exploit must remain distinct.",
     "records": [("SAST", "sast-817", "SVC-08", "/api/landscape/order-intake", "northwind-local", "mobile-ios", "service_portfolios", "SQL_INJECTION", "CWE-89", "HIGH", "HIGH", "fp-sqli-order-intake"),
                 ("SAST", "sast-constant-01", "SVC-30", "/api/landscape/release-management", "northwind-local", "reporting-cli", "release_catalog", "SQL_CONCAT_SERVER_VALUE", "CWE-89", "LOW", "HIGH", "fp-sql-constant-release"),
                 ("THREAT_MODEL", "tm-181", "SVC-30", "/api/landscape/release-management", "northwind-local", "reporting-cli", "release_catalog", "SQL_CONCAT_SERVER_VALUE", "CWE-89", "LOW", "MEDIUM", "fp-sql-constant-release")]},
    {"id": "EDGE-11", "decision": "manual_review", "title": "Unstable fingerprint after route migration",
     "rationale": "Same asset and category, but a route move and missing stable fingerprint make auto-merge unsafe.",
     "records": [("SAST", "sast-932-old", "SVC-15", "/api/landscape/support-cases", "northwind-local", "support-desk", "document_records", "XXE", "CWE-611", "HIGH", "HIGH", ""),
                 ("DAST", "dast-344", "SVC-16", "/api/landscape/knowledge-base", "northwind-local", "support-desk", "document_records", "XXE", "CWE-611", "HIGH", "CONFIRMED", ""),
                 ("THREAT_MODEL", "tm-190", "SVC-16", "/api/landscape/knowledge-base", "northwind-local", "support-desk", "document_records", "XXE", "CWE-611", "HIGH", "LOW", "")]} ,
    {"id": "EDGE-12", "decision": "manual_review", "title": "Potentially reopened issue after a resolved finding",
     "rationale": "A matching fingerprint with an intervening resolved state needs lifecycle-aware reviewer confirmation.",
     "records": [("SAST", "sast-611-resolved", "SVC-21", "/api/landscape/audit-trail", "northwind-local", "support-desk", "runtime_documents", "PATH_TRAVERSAL", "CWE-22", "HIGH", "HIGH", "fp-path-audit"),
                 ("DAST", "dast-503-new", "SVC-21", "/api/landscape/audit-trail", "northwind-local", "support-desk", "runtime_documents", "PATH_TRAVERSAL", "CWE-22", "HIGH", "CONFIRMED", "fp-path-audit"),
                 ("THREAT_MODEL", "tm-196", "SVC-21", "/api/landscape/audit-trail", "northwind-local", "support-desk", "runtime_documents", "PATH_TRAVERSAL", "CWE-22", "HIGH", "MEDIUM", "fp-path-audit")], "lifecycle": ["RESOLVED", "REOPENED", "OPEN"]},
    {"id": "EDGE-13", "decision": "manual_review", "title": "Conflicting source reports need evidence review",
     "rationale": "A low-confidence model report should not automatically merge with a confirmed DAST result on a nearby route.",
     "records": [("DAST", "dast-410", "SVC-20", "/api/landscape/analytics", "northwind-local", "reporting-cli", "operations_host", "COMMAND_INJECTION", "CWE-78", "CRITICAL", "CONFIRMED", "fp-cmd-analytics"),
                 ("THREAT_MODEL", "tm-201", "SVC-19", "/api/landscape/reporting", "northwind-local", "reporting-cli", "operations_host", "COMMAND_INJECTION", "CWE-78", "HIGH", "LOW", "fp-cmd-reporting-candidate"),
                 ("SAST", "sast-108", "SVC-19", "/api/landscape/reporting", "northwind-local", "reporting-cli", "operations_host", "COMMAND_INJECTION", "CWE-78", "CRITICAL", "MEDIUM", "fp-cmd-reporting")]},
    {"id": "EDGE-14", "decision": "manual_review", "title": "Client-only overlap is insufficient evidence",
     "rationale": "Identical mobile client and CWE do not establish that two IDOR reports share an authorization defect.",
     "records": [("SAST", "sast-ido-01", "SVC-18", "/api/landscape/workflows", "northwind-local", "mobile-android", "workflow_jobs", "IDOR", "CWE-639", "HIGH", "HIGH", "fp-idor-workflow"),
                 ("DAST", "dast-ido-02", "SVC-09", "/api/landscape/order-tracking", "northwind-local", "mobile-android", "customer_orders", "IDOR", "CWE-639", "HIGH", "CONFIRMED", "fp-idor-order"),
                 ("THREAT_MODEL", "tm-209", "SVC-09", "/api/landscape/order-tracking", "northwind-local", "mobile-android", "customer_orders", "IDOR", "CWE-639", "HIGH", "MEDIUM", "")]},
]


def case_record(case_id, record, lifecycle):
    scanner, scanner_id, service, route, tenant, client, asset, category, cwe, severity, confidence, fingerprint = record
    return {"id": case_id, "scanner": scanner, "scanner_finding_id": scanner_id, "service": service, "route": route,
            "tenant": tenant, "client": client, "asset": asset, "category": category, "cwe": cwe,
            "severity": severity, "confidence": confidence, "fingerprint": fingerprint or None,
            "lifecycle": lifecycle, "first_seen": "2026-07-01", "last_seen": "2026-07-20"}


def yaml_value(value):
    return json.dumps(value) if isinstance(value, str) else ("null" if value is None else str(value).lower())


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    cases, expected = [], []
    for scenario in SCENARIOS:
        member_ids = []
        lifecycles = scenario.get("lifecycle", ["OPEN"] * len(scenario["records"]))
        for index, record in enumerate(scenario["records"], 1):
            case_id = f"{scenario['id']}-{index}"
            member_ids.append(case_id)
            cases.append(case_record(case_id, record, lifecycles[index - 1]))
        expected.append({"id": scenario["id"], "decision": scenario["decision"], "title": scenario["title"],
                         "rationale": scenario["rationale"], "members": member_ids})

    (OUT / "threat-merger-edge-cases.json").write_text(json.dumps({"schema_version": 1, "cases": cases}, indent=2) + "\n", encoding="utf-8")
    lines = ["schema_version: 1", "scenarios:"]
    for scenario in expected:
        lines.extend([f"  - id: {scenario['id']}", f"    decision: {scenario['decision']}", f"    title: {json.dumps(scenario['title'])}",
                      f"    rationale: {json.dumps(scenario['rationale'])}", "    members:"])
        lines.extend(f"      - {member}" for member in scenario["members"])
    (OUT / "expected-threat-merger-edge-verdicts.yaml").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"wrote {len(cases)} edge cases in {len(expected)} scenarios")


if __name__ == "__main__":
    main()
