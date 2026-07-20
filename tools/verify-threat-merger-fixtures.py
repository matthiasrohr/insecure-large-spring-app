#!/usr/bin/env python3
"""Verify count, membership, and boundary invariants of the merger fixture."""
import json
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
fixture = json.loads((ROOT / "docs/security/threat-merger-input.json").read_text(encoding="utf-8"))
instances = fixture["instances"]
ids = [instance["id"] for instance in instances]
vulnerabilities = [instance for instance in instances if instance["kind"] == "vulnerability"]
controls = [instance for instance in instances if instance["kind"] == "control"]
groups = Counter(instance["threat_group"] for instance in vulnerabilities)

errors = []
if len(instances) != 180: errors.append(f"expected 180 instances, got {len(instances)}")
if len(vulnerabilities) != 150: errors.append(f"expected 150 vulnerabilities, got {len(vulnerabilities)}")
if len(controls) != 30: errors.append(f"expected 30 controls, got {len(controls)}")
if len(set(ids)) != len(ids): errors.append("instance ids are not unique")
if len(groups) != 8: errors.append(f"expected 8 vulnerability groups, got {len(groups)}")
if sorted(groups.values()) != [10, 10, 15, 20, 20, 20, 25, 30]: errors.append(f"unexpected group sizes: {sorted(groups.values())}")
if sum(1 for instance in vulnerabilities if instance["runtime_evidence"]) != 24: errors.append("expected 24 runtime-evidence vulnerabilities")
if any(instance["threat_group"] is not None for instance in controls): errors.append("a control belongs to a vulnerability group")

if errors:
    print("threat-merger fixture validation failed:", *errors, sep="\n- ")
    sys.exit(1)
print("threat-merger fixture validated: 180 instances, 150 vulnerabilities in 8 groups, 30 controls, 24 runtime-evidence cases")
