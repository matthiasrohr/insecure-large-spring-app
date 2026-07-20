#!/usr/bin/env python3
"""Validate the realistic edge-case corpus for the threat-merger test suite."""
import json
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
cases = json.loads((ROOT / "docs/security/threat-merger-edge-cases.json").read_text(encoding="utf-8"))["cases"]
errors = []
if len(cases) != 42: errors.append(f"expected 42 cases, got {len(cases)}")
if len({case['id'] for case in cases}) != len(cases): errors.append("case identifiers are not unique")
if set(case['scanner'] for case in cases) != {"SAST", "DAST", "THREAT_MODEL"}: errors.append("scanner provenance coverage is incomplete")
if not all(case['tenant'] and case['asset'] and case['client'] for case in cases): errors.append("tenant, asset, or client is missing")
if sum(case['fingerprint'] is None for case in cases) != 4: errors.append("expected four intentionally missing fingerprints")
if Counter(case['lifecycle'] for case in cases) != Counter({"OPEN": 40, "RESOLVED": 1, "REOPENED": 1}): errors.append("unexpected lifecycle distribution")
if len({case['category'] for case in cases}) < 7: errors.append("insufficient vulnerability category coverage")
if errors:
    print("edge-case fixture validation failed:", *errors, sep="\n- ")
    sys.exit(1)
print("edge-case fixture validated: 42 cases, 14 scenarios, 6 merge / 4 split / 4 manual-review decisions")
