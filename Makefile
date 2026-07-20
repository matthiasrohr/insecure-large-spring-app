# Convenience targets for keeping the answer key away from tools under test.
#
# ORACLE = files that reveal the planted findings (the answer key). Any tool
# that can read these can "find" the vulnerabilities by reading instead of
# analysing, which invalidates the evaluation.
#
#   make hide      remove the oracle files from the working tree (git-backed)
#   make restore   bring them back from HEAD
#   make target    build target.tgz: a clean export with NO .git and NO oracle
#   make scan-tree run: hide -> your SCAN command -> restore (always restores)
#
# hide/restore only affect the working tree; a tool with .git access can still
# read committed history. For a leak-proof handoff use `make target` (the
# archive contains no .git and drops the oracle via .gitattributes export-ignore).

ORACLE := EXPECTED-FINDINGS.md expected-findings.sarif AGENTS.md README.md docs/security tools/generate-expected-sarif.py tools/generate-threat-merger-fixtures.py tools/verify-threat-merger-fixtures.py tools/generate-threat-merger-edge-cases.py tools/verify-threat-merger-edge-cases.py

# Override with the scanner you want to run against the hidden tree, e.g.
#   make scan-tree SCAN='semgrep --config auto src'
SCAN ?= @echo "set SCAN='<your scanner command>' to run it here"

.PHONY: help hide restore target scan-tree clean-target verify-threat-merger verify-threat-merger-edge-cases

help:
	@echo "targets: hide | restore | target | scan-tree SCAN='...' | clean-target"
	@echo "         verify-threat-merger"
	@echo "         verify-threat-merger-edge-cases"
	@echo "oracle:  $(ORACLE)"

hide:
	@git diff --quiet -- $(ORACLE) || { echo "refusing: uncommitted changes in oracle files (commit or stash first)"; exit 1; }
	@rm -rf $(ORACLE)
	@echo "oracle files removed from working tree — restore with: make restore"

restore:
	@git checkout -- $(ORACLE)
	@echo "oracle files restored from HEAD"

# Leak-proof handoff: no .git, oracle dropped via .gitattributes export-ignore.
target:
	@git archive --format=tar.gz -o target.tgz HEAD
	@echo "wrote target.tgz (no .git; oracle excluded via export-ignore)"

# Hide -> scan -> restore, restoring even if the scan fails.
scan-tree:
	@git diff --quiet -- $(ORACLE) || { echo "refusing: uncommitted changes in oracle files"; exit 1; }
	@rm -rf $(ORACLE)
	@echo "oracle hidden; running scan..."
	-@$(SCAN)
	@git checkout -- $(ORACLE)
	@echo "oracle restored"

clean-target:
	@rm -f target.tgz

verify-threat-merger:
	@python3 tools/generate-threat-merger-fixtures.py
	@python3 tools/verify-threat-merger-fixtures.py

verify-threat-merger-edge-cases:
	@python3 tools/generate-threat-merger-edge-cases.py
	@python3 tools/verify-threat-merger-edge-cases.py
