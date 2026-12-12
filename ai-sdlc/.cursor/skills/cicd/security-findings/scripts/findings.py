#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Deterministic core of the security-findings skill: CI build-failure triage (stdlib only, macOS + Windows).

Scope: a Harness execution that FAILED. It finds the failed leaf steps, reads only their logs, classifies
each failure (compile / unit test / lint / dependency install / Dockerfile / hadolint / Sonar BLOCKER or
Quality Gate / pipeline input / infra / deploy / unknown), extracts the error lines and file:line locations,
and says whether the Dev Agent can fix it in the repo or who else owns it. A successful run is not read.

  python findings.py logs    --execution <id> --org <org> --project <project> --out diagnose.json
  python findings.py fetch   --execution <id> --org <org> --project <project>
                             --out-steps steps.json --out-issues issues.json      # only when `logs` says needs_sto
  python findings.py analyze --diagnose diagnose.json [--issues issues.json --steps steps.json]
                             [--previous prev.json] --out-json out.json [--out-md triage.md]

`logs` reads the execution graph once (every step's status, stage and failure message) and downloads the
log of the failed leaf steps only. `fetch` reads the execution's STO results; it is needed only when a
failed step is a security scan (Sonar), because the scan log does not list the issues. `analyze` has no
network access. Nothing writes to Harness; values that look like secrets are masked before any output.
Outputs never overwrite an existing file (`logs` / `fetch`: exit 2). Exit codes: 0 ok, 1 Harness could
not be read, 2 bad input / refusing to overwrite.
"""
from __future__ import annotations

import argparse
import http.client
import importlib.util
import json
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

FAILED = {"failed", "errored"}
# Notification / decoration steps: their failure never explains a failed build.
NOTIFY_STEPS = {"cap_email_sg", "cap_send_email", "email_aqua_report", "pr_decorations",
                "pr_pending_statys", "email_conditional", "send_deployment_results"}
SONAR_STEPS = {"sonarqube_scan", "sonarqube_scan_pr"}
LINT_STEPS = {"dockerfile_lint"}
SCAN_STEPS = {"run_1", "aquasecurity_1", "scan_virtual", "gitleaks", "cap_verification", "base_image_check"}
SCAN_TYPES = {"sonarqube", "aquasecurity", "gitleaks", "security"}
MAX_EVIDENCE = 15
MAX_LOCATIONS = 50

SECRET_RX = re.compile(
    r"(?i)(token|secret|password|passwd|api[_-]?key|authorization|bearer|private[_-]?key)"
    r"(\s*[:=]\s*(?:bearer\s+|basic\s+)?|\s+)(['\"]?)([^\s'\",|]{6,})")
LONG_TOKEN = re.compile(r"[A-Za-z0-9+/_\-]{32,}={0,2}")
ANSI_RX = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")


def _looks_like_secret(tok: str) -> bool:
    """Long, mixed-case, digit-bearing run without separators = token / base64. Paths and image names
    (short lower-case segments between / - _) are kept, so file:line evidence stays readable."""
    if not (re.search(r"[A-Z]", tok) and re.search(r"[a-z]", tok) and re.search(r"\d", tok)):
        return False
    return max((len(s) for s in re.split(r"[/_\-]", tok)), default=0) >= 20


def mask(text: str) -> str:
    """Mask anything that looks like a secret value; keeps keys, drops values."""
    if not text:
        return text
    text = SECRET_RX.sub(lambda m: f"{m.group(1)}{m.group(2)}{m.group(3)}***", text)
    return LONG_TOKEN.sub(lambda m: "***" if _looks_like_secret(m.group(0)) else m.group(0), text)


def load(path: str | None):
    if not path:
        return None
    try:
        return json.loads(Path(path).read_text(encoding="utf-8"))
    except (OSError, ValueError) as e:
        sys.exit(f"[findings] cannot read {path}: {e}")


# ---------------------------------------------------------------- log lines
LOG_PREFIX_RX = re.compile(r"^\[[^\]]*\]\s*(?:info|error|warn|warning|debug):\s?")
BUILDKIT_PREFIX_RX = re.compile(r"^(?:#\d+\s+)?(?:\d+\.\d+\s+)?")
# Lines that look like errors but never explain a failure.
NOISE_RX = re.compile(r"(?i)registry cache (importer|exporter)|failed to read current commit information"
                      r"|^\s*\+ |Executing the following command|^echo ")


def clean_lines(text: str) -> list[str]:
    out = []
    for raw in ANSI_RX.sub("", text or "").splitlines():
        line = BUILDKIT_PREFIX_RX.sub("", LOG_PREFIX_RX.sub("", raw)).rstrip()
        if line.strip():
            out.append(line)
    return out


def log_text(entry: dict) -> str:
    log = entry.get("log")
    if isinstance(log, dict):
        return log.get("log_snippet", "") or ""
    return log if isinstance(log, str) and not log.startswith("(") else ""


# ---------------------------------------------------------------- classification rules
TS_RX = re.compile(r"(\S+?)\((\d+),(\d+)\): error (TS\d+): (.+)")
NEXT_TYPE_RX = re.compile(r"^(\./\S+?):(\d+):(\d+)\s*$")          # next build: `./src/x.tsx:12:5` then `Type error: …`
ESLINT_LINE_RX = re.compile(r"^\s+(\d+):(\d+)\s+error\s+(.+?)\s{2,}(\S+)\s*$")
ESLINT_FILE_RX = re.compile(r"^(/\S+|\S+\.(?:ts|tsx|js|jsx|mjs|cjs))\s*$")
HADOLINT_RX = re.compile(r"(\S+?):(\d+) ((?:DL|SC)\d{4}) (error|warning|info|style): (.+)")
VITEST_FAIL_RX = re.compile(r"^\s*(?:FAIL|×|✗)\s+(\S+\.(?:test|spec)\.\w+)(?:\s+>\s+(.+))?")

COMPILE_RX = re.compile(r"error TS\d+|Failed to type check|^Type error:|SyntaxError:|Module not found"
                        r"|Cannot find module|Failed to compile|error during build")
TEST_RX = re.compile(r"(?i)Tests?:?\s+\d+ failed|Test Files\s+\d+ failed|AssertionError|\bFAIL\s+\S+\.(test|spec)\."
                     r"|coverage threshold|ERROR: Coverage for")
LINT_RX = re.compile(r"✖ \d+ problems?|\d+ errors? and \d+ warnings?|eslint.*error")
DEP_RX = re.compile(r"ERR_PNPM_\w+|npm ERR!|ERESOLVE|frozen-lockfile|lockfile.*(not up to date|outdated)"
                    r"|No matching version found|ETARGET")
AUTH_RX = re.compile(r"(?i)\bE?40[13]\b|unauthori[sz]ed|Unable to authenticate|insufficient_scope|pull access denied"
                     r"|authentication required")
DOCKER_RX = re.compile(r"failed to compute cache key|COPY failed|\": not found|dockerfile parse error"
                       r"|unknown instruction|failed to solve: failed to read dockerfile")
INPUT_RX = re.compile(r"(?i)invalid reference format|invalid tag|unresolved expression|<\+[a-z]|Invalid request:"
                      r"|input set|required.*input|is not a valid")
INFRA_RX = re.compile(r"(?i)i/o timeout|connection reset|connection refused|context deadline exceeded|TLS handshake"
                      r"|no space left|OOMKilled|exit code 137|signal: killed|503 Service|502 Bad Gateway"
                      r"|delegate|Too Many Requests|rate limit")
DOCKER_INSTR_RX = re.compile(r"^\s*\d+\s*\|\s*>>>")               # BuildKit: the failing Dockerfile instruction
GENERIC_ERR_RX = re.compile(r"(?i)\berror\b|\bfailed\b|ERR!|fatal|exception|✖|cannot |not found|denied|invalid")

TS_HINTS = {
    "TS6305": "project-reference output missing: a referenced library was not built before this project "
              "(check tsconfig `references` / Nx `dependsOn` build order, or a stale `dist/out-tsc` path)",
    "TS6133": "declared but never read (noUnusedLocals / noUnusedParameters): remove or use the symbol",
    "TS6192": "all imports unused: remove the import",
    "TS7006": "implicit any: add a type annotation",
    "TS7031": "implicit any in a destructured parameter: add a type",
    "TS2307": "cannot find module: missing dependency, wrong import path or missing type declarations",
    "TS2304": "cannot find name: missing import or declaration",
    "TS2322": "type not assignable: fix the value or the declared type",
    "TS2339": "property does not exist on the type",
    "TS2345": "argument type mismatch",
    "TS2554": "wrong number of arguments",
    "TS18048": "value possibly undefined: add a guard",
    "TS2532": "object possibly undefined: add a guard",
}

# category -> (fixable by, owner, what to do, how the Dev Agent checks locally)
CATEGORIES = {
    "compile": ("dev", "DEV",
                "Fix the TypeScript / build errors listed (grouped by error code); fix the root cause of a code "
                "that repeats across files once (e.g. TS6305 is one build-order / tsconfig problem, not N files)",
                "build-verify (the profile's code.build steps for the repo)"),
    "unit_test": ("dev", "DEV",
                  "Fix the failing tests or the code they cover; for a coverage threshold, add the missing tests "
                  "(unit-test-authoring)", "unit-test-runner"),
    "lint": ("dev", "DEV", "Fix the lint errors listed (rule shown per line)", "build-verify (lint step)"),
    "dependency_install": ("dev", "DEV",
                           "Regenerate / fix the lockfile with the repo's own package manager version, or pin the "
                           "missing version; never add a dependency the repo doesn't use",
                           "build-verify (install --frozen-lockfile)"),
    "docker_build": ("dev", "DEV",
                     "Fix the failing Dockerfile instruction shown (missing file in the build context, wrong path, "
                     "bad stage reference)", "none locally unless docker is available; the re-run decides"),
    "dockerfile_lint": ("dev", "DEV",
                        "Fix the hadolint error-level rules listed (the step fails on `error`; warnings don't block)",
                        "hadolint <Dockerfile> if installed, else the rule list"),
    "sonar_blocker": ("dev", "DEV + reviewer",
                      "Fix the Sonar BLOCKER issues listed (STO Critical); the change is reviewed in the PR",
                      "none locally; the re-run's Sonar scan decides"),
    "sonar_quality_gate": ("dev", "DEV",
                           "The Sonar Quality Gate policy failed with no BLOCKER issue: open the Sonar project page "
                           "(link) to see which gate condition failed, then fix that",
                           "none locally; the re-run's Sonar scan decides"),
    "security_scan": ("human", "DEV + security team",
                      "A security scan step failed the run: read the STO results (link); fix or file an exemption "
                      "(a person does that in STO)", "none"),
    "pipeline_input": ("human", "whoever triggers: re-trigger via /cicd-agent with corrected inputs",
                       "A runtime input is invalid (e.g. an image tag or a missing value): correct it on the next "
                       "trigger; no code change", "none"),
    "registry_auth": ("human", "DevOps",
                      "A registry / artifact credential was refused: DevOps checks the connector or token; re-run "
                      "after", "none"),
    "infra": ("human", "DevOps (or re-run)",
              "Platform / environment problem (timeout, delegate, network, resources): re-run once; if it repeats, "
              "hand to DevOps", "none"),
    "deploy": ("human", "DevOps / TL",
               "A deployment (CD) stage failed: hand the stage, step and error to DevOps / TL; not fixed in the repo "
               "by this toolchain", "none"),
    "unknown": ("human", "DEV (judge from the evidence)",
                "No known pattern matched: read the evidence lines and decide", "none"),
}


# ---------------------------------------------------------------- failed steps (from the `logs` file)
def stage_of(fqn: str) -> str | None:
    m = re.search(r"pipeline\.stages\.([^.]+)", fqn or "")
    return m.group(1) if m else None


def failed_leaves(entries: list[dict]) -> list[dict]:
    """Failed nodes that no other failed node lies under (the step that actually broke, not its groups)."""
    failed = [e for e in entries if (e.get("status") or "").lower() in FAILED and e.get("base_fqn")]
    fqns = [e["base_fqn"] for e in failed]
    leaves = [e for e in failed if not any(f != e["base_fqn"] and f.startswith(e["base_fqn"] + ".") for f in fqns)]
    return leaves


def phase_of(entry: dict, entries: list[dict]) -> str:
    stage = stage_of(entry.get("base_fqn", ""))
    for e in entries:
        if e.get("base_fqn") == f"pipeline.stages.{stage}":
            return "ci" if e.get("step_type") == "IntegrationStageStepPMS" else "cd"
    return "ci" if (stage or "").upper() == "CI" else "cd"


def is_sonar(entry: dict) -> bool:
    return ((entry.get("identifier") or "").lower() in SONAR_STEPS
            or (entry.get("step_type") or "").lower() == "sonarqube")


def is_scan(entry: dict) -> bool:
    return ((entry.get("identifier") or "").lower() in SCAN_STEPS
            or (entry.get("step_type") or "").lower() in SCAN_TYPES)


# ---------------------------------------------------------------- STO (Sonar issues of the failed scan)
def collect_issues(raw) -> tuple[list[dict], list[str]]:
    pages = raw if isinstance(raw, list) else [raw] if raw else []
    items: dict[str, dict] = {}
    warnings: list[str] = []
    totals, got = {"new": 0, "existing": 0}, {"new": 0, "existing": 0}
    for p in pages:
        if not isinstance(p, dict):
            continue
        if p.get("unavailable"):
            warnings.append(f"STO results unavailable: {p['unavailable']}")
        for it in p.get("items", []):
            if it.get("id"):
                items[it["id"]] = it
        totals["new"] = max(totals["new"], int(p.get("new_total") or 0))
        totals["existing"] = max(totals["existing"], int(p.get("existing_total") or 0))
    for it in items.values():
        got[it.get("_partition", "new")] = got.get(it.get("_partition", "new"), 0) + 1
    for part in ("new", "existing"):
        if totals[part] > got.get(part, 0):
            warnings.append(f"STO {part} partition: read {got.get(part, 0)} of {totals[part]} issues - "
                            "re-run `fetch` with a new timestamp before trusting the list")
    return list(items.values()), warnings


def sonar_blockers(issues: list[dict], sto_steps: list[dict]) -> list[dict]:
    """STO Critical issues of the Sonar scan = SonarQube BLOCKER (SonarQube CRITICAL maps to STO High,
    which does not fail `fail_on_severity: critical`). Without the STO step list, issues of other scanners
    (Aqua SCA, Gitleaks secrets) are excluded by type so an image CVE never counts as a BLOCKER."""
    sonar_scans = {s.get("scanId") for s in sto_steps if "sonar" in str(s.get("scanTool") or "").lower()}
    out = []
    for it in issues:
        if sonar_scans:
            if it.get("scanId") not in sonar_scans:
                continue
        elif str(it.get("type") or "").upper() in NON_SONAR_TYPES:
            continue
        if (it.get("severityCode") or "").lower() != "critical":
            continue
        out.append({"title": mask(it.get("title") or ""), "key": it.get("key"), "type": it.get("type"),
                    "occurrences": it.get("numOccurrences"), "link": it.get("openInHarness")})
    return out


NON_SONAR_TYPES = {"SCA", "SECRET", "CONTAINER", "MISCONFIG", "IAC", "CODE_COVERAGE"}
SONAR_COUNT_RX = re.compile(r'^\s*"(Critical|NewCritical|High|ExternalPolicyFailures)":\s*(\d+)')
SONAR_FOS_RX = re.compile(r"fail_on_severity is set to (\w+)(.*)")
SONAR_DASH_RX = re.compile(r"you can find the results at: (\S+)")
SONAR_SCANNER_FAIL_RX = re.compile(r"EXECUTION FAILURE|Error during SonarScanner execution|SonarScanner.*(?:failed|error)",
                                   re.I)
POLICY_RX = re.compile(r"(?i)polic(?:y|ies)|quality.?gate|opa")


def sonar_summary(lines: list[str]) -> dict:
    """What the STO Sonar plugin prints at the end of the step: severity counts, the fail_on_severity
    verdict, the dashboard URL, and whether the scanner itself failed."""
    s: dict = {"critical": None, "new_critical": None, "high": None, "policy_failures": None,
               "threshold": None, "threshold_reached": None, "dashboard": None, "scanner_failed": False}
    in_results = False
    keys = {"Critical": "critical", "NewCritical": "new_critical", "High": "high",
            "ExternalPolicyFailures": "policy_failures"}
    for ln in lines:
        if ln.startswith("Scan Results:"):
            in_results = True
            continue
        if in_results:
            m = SONAR_COUNT_RX.match(ln)
            if m:
                s[keys[m.group(1)]] = int(m.group(2))
            elif ln.strip() == "}":
                in_results = False
        m = SONAR_FOS_RX.search(ln)
        if m:
            s["threshold"] = m.group(1).lower()
            s["threshold_reached"] = "not reached" not in m.group(2)
        m = SONAR_DASH_RX.search(ln)
        if m:
            s["dashboard"] = m.group(1)
        if SONAR_SCANNER_FAIL_RX.search(ln):
            s["scanner_failed"] = True
    return s


# ---------------------------------------------------------------- classify one failed step
def _dedupe(lines: list[str], limit: int) -> list[str]:
    seen, out = set(), []
    for ln in lines:
        s = ln.strip()
        if s.startswith(("ERROR: process \"/bin/sh -c", "ERROR: failed to build: failed to solve: process")):
            s = s[:160] + " …"   # the echoed RUN command; the failing instruction is shown separately
        k = s[:200]
        if k and k not in seen:
            seen.add(k)
            out.append(mask(s[:300]))
    return out[-limit:]


INVALID_TAG_RX = re.compile(r'invalid tag "([^"]+)"')


def input_notes(lines: list[str]) -> list[str]:
    """Name the bad value when the log says which one it is."""
    notes = []
    for ln in lines:
        m = INVALID_TAG_RX.search(ln)
        if m:
            ref = m.group(1)
            host, _, rest = ref.partition("/")
            tag = rest.split(":", 1)[1] if ":" in rest else ""   # host may carry a :port; the tag follows the repo
            bad = sorted(set(re.sub(r"[A-Za-z0-9_.-]", "", tag)))
            if tag and bad:
                notes.append(f"image tag `{mask(tag)}` contains {' '.join(repr(c) for c in bad)}: docker tags allow "
                             "only [A-Za-z0-9_.-] (a branch name used as `customtag`?) - pass a tag without them")
    return sorted(set(notes))


def extract_locations(lines: list[str]) -> list[dict]:
    locs, cur_file, pending = [], None, None
    for ln in lines:
        m = TS_RX.search(ln)
        if m:
            f, l, c, code, msg = m.groups()
            locs.append({"file": f, "line": int(l), "col": int(c), "code": code, "message": mask(msg.strip())})
            continue
        m = HADOLINT_RX.search(ln)
        if m:
            f, l, rule, level, msg = m.groups()
            locs.append({"file": f, "line": int(l), "col": None, "code": rule, "level": level,
                         "message": mask(msg.strip())})
            continue
        m = NEXT_TYPE_RX.match(ln)
        if m:
            pending = {"file": m.group(1), "line": int(m.group(2)), "col": int(m.group(3)), "code": "next"}
            continue
        if pending and ln.startswith("Type error:"):
            locs.append({**pending, "message": mask(ln[len("Type error:"):].strip())})
            pending = None
            continue
        m = ESLINT_FILE_RX.match(ln)
        if m:
            cur_file = m.group(1)
            continue
        m = ESLINT_LINE_RX.match(ln)
        if m and cur_file:
            locs.append({"file": cur_file, "line": int(m.group(1)), "col": int(m.group(2)), "code": m.group(4),
                         "message": mask(m.group(3))})
            continue
        m = VITEST_FAIL_RX.match(ln)
        if m:
            locs.append({"file": m.group(1), "line": None, "col": None, "code": "test",
                         "message": mask(m.group(2) or "failed")})
    seen, out = set(), []
    for loc in locs:
        k = (loc["file"], loc["line"], loc["code"], loc["message"][:80])
        if k not in seen:
            seen.add(k)
            out.append(loc)
    return out


def categorize(entry: dict, lines: list[str], phase: str) -> str:
    ident = (entry.get("identifier") or "").lower()
    fqn = (entry.get("base_fqn") or "").lower()
    types = " ".join((entry.get("failure") or {}).get("types") or []).upper()
    useful = [ln for ln in lines if not NOISE_RX.search(ln)]
    text = "\n".join(useful + [str((entry.get("failure") or {}).get("message") or "")])
    if phase == "cd":
        return "deploy"
    if ident in LINT_STEPS:
        return "dockerfile_lint"
    if is_sonar(entry):
        return "sonar"
    if is_scan(entry):
        return "security_scan"
    if ".unit_test." in fqn or TEST_RX.search(text):
        return "unit_test" if not COMPILE_RX.search(text) or ".unit_test." in fqn else "compile"
    if COMPILE_RX.search(text):
        return "compile"
    if LINT_RX.search(text):
        return "lint"
    if DEP_RX.search(text):
        return "registry_auth" if AUTH_RX.search(text) else "dependency_install"
    if DOCKER_RX.search(text):
        return "docker_build"
    if INPUT_RX.search(text):
        return "pipeline_input"
    if AUTH_RX.search(text):
        return "registry_auth"
    if "TIMEOUT" in types or "DELEGATE" in types or "CONNECTIVITY" in types or INFRA_RX.search(text):
        return "infra"
    return "unknown"


def triage_step(entry: dict, entries: list[dict], issues: list[dict], sto_steps: list[dict],
                have_sto: bool) -> dict:
    phase = phase_of(entry, entries)
    lines = clean_lines(log_text(entry))
    cat = categorize(entry, lines, phase)
    notes: list[str] = []
    blockers: list[dict] = []
    sonar: dict | None = None
    if cat == "sonar":
        sonar = sonar_summary(lines)
        fail = entry.get("failure") or {}
        types = " ".join(fail.get("types") or []).upper()
        blockers = sonar_blockers(issues, sto_steps)
        log_blockers = (sonar["critical"] or 0) > 0 or bool(sonar["threshold_reached"])
        policy = bool(POLICY_RX.search(str(fail.get("message") or "")) or "POLICY" in types
                      or (sonar["policy_failures"] or 0) > 0)
        if sonar["scanner_failed"] or "TIMEOUT" in types or (INFRA_RX.search("\n".join(lines)) and not log_blockers):
            cat = "infra"
            notes.append("the Sonar scanner itself failed (not a code finding) - re-run once, then DevOps")
        elif blockers or log_blockers:
            cat = "sonar_blocker"
            if not blockers:
                n = sonar["critical"]
                notes.append(f"{n if n is not None else 'some'} BLOCKER issue(s) per the scan log; the list needs "
                             "the STO results - run `findings.py fetch`, then analyze again")
        elif policy or sonar["threshold_reached"] is False or have_sto:
            cat = "sonar_quality_gate"
            notes.append("no BLOCKER: the Sonarqube_Quality_Gate policy failed - the failed gate condition is on the "
                         "Sonar dashboard (STO does not receive the Quality Gate details)")
        else:
            cat = "sonar_quality_gate"
            notes.append("STO results not read: BLOCKER issues unknown - run `findings.py fetch`, then analyze again")
    fixable, owner, action, local = CATEGORIES[cat]
    needs_sto = any("findings.py fetch" in n for n in notes)
    locs = extract_locations(lines)
    useful = [ln for ln in lines if not NOISE_RX.search(ln)]
    evidence = _dedupe([ln for ln in useful if GENERIC_ERR_RX.search(ln) and not TS_RX.search(ln)], MAX_EVIDENCE)
    instr = _dedupe([ln for ln in useful if DOCKER_INSTR_RX.match(ln)], 8)
    codes: dict[str, int] = {}
    for loc in locs:
        codes[loc["code"]] = codes.get(loc["code"], 0) + 1
    hints = {c: TS_HINTS[c] for c in codes if c in TS_HINTS}
    if not lines:
        notes.append("no log for this step (expired, not fetched or empty) - classified from its failure message only")
    if cat == "dockerfile_lint":
        locs = [l for l in locs if l.get("level") == "error"] or locs
    if cat == "pipeline_input":
        notes += input_notes(lines)
    msg = (entry.get("failure") or {}).get("message")
    return {
        "stage": stage_of(entry.get("base_fqn", "")), "step": entry.get("identifier"), "name": entry.get("name"),
        "step_type": entry.get("step_type"), "phase": phase, "category": cat, "fixable": fixable, "owner": owner,
        "message": mask(msg) if msg else None, "evidence": evidence, "failing_instruction": instr,
        "locations": locs[:MAX_LOCATIONS], "locations_total": len(locs), "codes": codes, "code_hints": hints,
        "sonar_blockers": blockers, "sonar": sonar, "needs_sto": needs_sto,
        "action": action, "local_check": local, "notes": notes,
    }


# ---------------------------------------------------------------- analyze
ICON = {"build_failed": "🔴", "deploy_failed": "🟠", "unavailable": "⚪", "not_failed": "🟢"}
LABEL = {"compile": "compile / type check", "unit_test": "unit tests", "lint": "lint",
         "dependency_install": "dependency install", "docker_build": "Dockerfile instruction",
         "dockerfile_lint": "hadolint", "sonar_blocker": "Sonar BLOCKER", "sonar_quality_gate": "Sonar Quality Gate",
         "security_scan": "security scan", "pipeline_input": "pipeline input", "registry_auth": "registry credential",
         "infra": "platform / infra", "deploy": "deployment", "unknown": "unrecognised"}


def signature(f: dict) -> set[str]:
    base = f"{f['category']}:{f['step']}"
    locs = {f"{base}:{l['file']}:{l.get('line')}:{l['code']}" for l in f.get("locations", [])}
    locs |= {f"{base}:sonar:{b['key']}" for b in f.get("sonar_blockers", [])}
    return locs or {base}


def compare(current: list[dict], previous: dict | None) -> dict | None:
    """Re-run check: is the previous round's failure gone, still there, or replaced by a new one?"""
    if previous is None:
        return None
    prev_f = previous.get("failures") or []
    cur = set().union(*[signature(f) for f in current]) if current else set()
    prev = set().union(*[signature(f) for f in prev_f]) if prev_f else set()
    return {"previous_verdict": previous.get("verdict"), "resolved": sorted(prev - cur),
            "remaining": sorted(prev & cur), "new": sorted(cur - prev)}


def execution_info(diag: dict) -> dict:
    e = diag.get("execution") or {}
    x = e.get("execution") or {}
    return {"id": x.get("id"), "pipeline": (e.get("pipeline") or {}).get("name"), "build": x.get("run_sequence"),
            "status": x.get("status"), "url": e.get("openInHarness")}


def analyze(a) -> dict:
    diag = load(a.diagnose) or {}
    exe = execution_info(diag)
    entries = list((diag.get("all_step_logs") or {}).values())
    issues, warnings = collect_issues(load(a.issues)) if getattr(a, "issues", None) else ([], [])
    sto_steps = (load(a.steps) or {}).get("items", []) if getattr(a, "steps", None) else []
    notes = [f"step log not read ({err}) - its failure is classified from the message only; re-run `logs`"
             for err in diag.get("log_errors") or []]
    failures: list[dict] = []
    status = (exe.get("status") or "").lower()
    if status in FAILED:
        for e in failed_leaves(entries):
            if (e.get("identifier") or "").lower() in NOTIFY_STEPS:
                notes.append(f"notification step `{e.get('identifier')}` failed (not a build failure)")
                continue
            failures.append(triage_step(e, entries, issues, sto_steps, bool(getattr(a, "issues", None))))
    for i, f in enumerate(failures, 1):
        f["id"] = f"B{i}"
    if not entries:
        verdict, line = "unavailable", "⚪ Failure cause unavailable: the execution graph was not read (run `logs`)"
    elif status not in FAILED:
        verdict, line = "not_failed", f"🟢 Execution {exe.get('status') or '?'}: no build failure to triage"
    elif not failures:
        verdict, line = "unavailable", "⚪ Execution failed but no failed step was found in the graph - open it in Harness"
    else:
        verdict = "build_failed" if any(f["phase"] == "ci" for f in failures) else "deploy_failed"
        main = next((f for f in failures if f["phase"] == "ci"), failures[0])
        n_dev = sum(1 for f in failures if f["fixable"] == "dev")
        what = LABEL[main["category"]]
        if main["locations_total"]:
            what += f", {main['locations_total']} location(s)"
        elif main["sonar_blockers"]:
            what += f", {len(main['sonar_blockers'])} BLOCKER"
        tail = (f" · Dev-fixable {n_dev}/{len(failures)} → /dev-agent" if n_dev
                else f" · not a code fix → {main['owner']}")
        line = (f"{ICON[verdict]} {'Build' if verdict == 'build_failed' else 'Deploy'} failed at "
                f"{main['stage']} › {main['step']} ({what}){tail}")
    return {
        "execution": exe, "verdict": verdict, "card_line": line, "failures": failures,
        "dev_fixable": sum(1 for f in failures if f["fixable"] == "dev"),
        "vs_previous": compare(failures, load(a.previous) if getattr(a, "previous", None) else None),
        "notes": sorted(set(notes)), "warnings": warnings,
        "needs_sto": any(f["needs_sto"] for f in failures) or (
            any(f["category"] == "security_scan" for f in failures) and not getattr(a, "issues", None)),
    }


def render(r: dict) -> str:
    e = r.get("execution") or {}
    out = [f"# Build failure triage — {e.get('pipeline') or '?'} #{e.get('build') or '?'} · {e.get('status') or '?'}",
           "", f"**Verdict**: {r['card_line']}", f"**Execution**: {e.get('url') or e.get('id') or '?'}"]
    vp = r.get("vs_previous")
    if vp is not None:
        out.append(f"**vs. previous round** ({vp['previous_verdict']}): resolved {len(vp['resolved'])} · "
                   f"remaining {len(vp['remaining'])} · new {len(vp['new'])}")
    for f in r["failures"]:
        who = "✅ /dev-agent can fix" if f["fixable"] == "dev" else f"👤 {f['owner']}"
        out += ["", f"## {f['id']} · {f['stage']} › {f['step']} — {LABEL[f['category']]} ({who})", ""]
        if f.get("message"):
            out.append(f"- **Harness message**: `{f['message']}`")
        out.append(f"- **What to do**: {f['action']}")
        out.append(f"- **Local check**: {f['local_check']}")
        sonar = f.get("sonar") or {}
        if sonar.get("dashboard"):
            out.append(f"- **Sonar dashboard**: {sonar['dashboard']}")
        if sonar.get("critical") is not None:
            out.append(f"- **Sonar scan counts**: BLOCKER (STO Critical) {sonar['critical']} · new {sonar.get('new_critical')}"
                       f" · STO High {sonar.get('high')} (does not fail CI) · policy failures {sonar.get('policy_failures')}")
        out += [f"- ⚠️ {n}" for n in f.get("notes", [])]
        if f["code_hints"]:
            out.append("- **Error codes**: " + "; ".join(f"`{c}` ×{f['codes'][c]} — {h}" for c, h in f["code_hints"].items()))
        if f["locations"]:
            out += ["", "| File | Line | Code | Message |", "|------|------|------|---------|"]
            for l in f["locations"][:20]:
                out.append(f"| `{l['file']}` | {l.get('line') or ''} | {l['code']} | {l['message']} |")
            if f["locations_total"] > 20:
                out.append(f"| … | | | {f['locations_total'] - 20} more in the JSON |")
        if f["sonar_blockers"]:
            out += ["", "| Sonar BLOCKER (STO Critical) | Occ. | Link |", "|------|------|------|"]
            for b in f["sonar_blockers"]:
                link = f"[STO]({b['link']})" if b.get("link") else ""
                out.append(f"| `{b['title']}` | {b.get('occurrences') or ''} | {link} |")
        if f["failing_instruction"]:
            out += ["", "Failing Dockerfile instruction:", "```"] + f["failing_instruction"] + ["```"]
        if f["evidence"]:
            out += ["", "Error lines (masked):", "```"] + f["evidence"] + ["```"]
    if r.get("notes") or r.get("warnings"):
        out += ["", "## Notes", ""] + [f"- ⚠️ {w}" for w in r.get("warnings", [])] + [f"- {n}" for n in r.get("notes", [])]
    return "\n".join(out) + "\n"


# ---------------------------------------------------------------- Harness REST (read-only)
STO_STEPS_PATH = "/sto/api/v2/frontend/pipeline-security/steps"
STO_ISSUES_PATH = "/sto/api/v2/frontend/pipeline-security/issues"
EXEC_GRAPH_PATH = "/pipeline/api/pipelines/execution/v2/{id}"
LOG_TOKEN_PATH = "/gateway/log-service/token"
LOG_BLOB_PATH = "/gateway/log-service/blob"
FETCH_TIMEOUT = 60
LOG_TIMEOUT = 30
FETCH_RETRIES = 3
PAGE_SIZE_MAX = 100
MAX_PAGES = 50
LOG_MAX_LINES = 3000  # per failed step, kept from the end (the error is at the end)


class HarnessReadError(Exception):
    """A read that failed for a reason worth retrying later (network, 5xx, bad JSON)."""


class LogUnavailable(Exception):
    """The log service answered but has no log for this key (expired, never written, no access)."""


class StoUnavailable(Exception):
    """STO answered but won't serve this execution (401 / 403 / 404: not licensed, no access)."""


def _platform_paths():
    """Load this skill's own platform_paths by path (never via sys.path: other skills ship one too)."""
    path = Path(__file__).resolve().parent / "platform_paths.py"
    spec = importlib.util.spec_from_file_location("_security_findings_platform_paths", path)
    if not spec or not spec.loader:
        raise RuntimeError(f"cannot load {path}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def http_getter(conn: dict):
    """GET <base><path>?<query> with the MCP's API key; retries transient failures (reads only)."""
    def get(path: str, query: dict) -> dict:
        q = {"accountIdentifier": conn["account_id"], "routingId": conn["account_id"],
             "accountId": conn["account_id"], **query}
        url = f"{conn['base_url']}{path}?{urllib.parse.urlencode(q)}"
        req = urllib.request.Request(url, method="GET", headers={"x-api-key": conn["api_key"],
                                                                 "Accept": "application/json"})
        last: Exception | None = None
        for attempt in range(1, FETCH_RETRIES + 1):
            try:
                with urllib.request.urlopen(req, timeout=FETCH_TIMEOUT) as resp:
                    return json.loads(resp.read().decode("utf-8"))
            except urllib.error.HTTPError as e:
                if e.code in (401, 403, 404):
                    raise StoUnavailable(f"HTTP {e.code} on {path}") from e
                if e.code < 500:
                    body = e.read().decode("utf-8", errors="replace")[:500]
                    raise HarnessReadError(f"HTTP {e.code} on {path}: {mask(body)}") from e
                last = e
            except (http.client.HTTPException, OSError, ValueError) as e:
                last = e
            if attempt < FETCH_RETRIES:
                time.sleep(2 * attempt)
        raise HarnessReadError(f"{path}: {last}")
    return get


def text_getter(conn: dict):
    """GET a log-service blob as text (log-service token first); retries transient failures."""
    state: dict = {}

    def raw(path: str, query: dict, headers: dict) -> str:
        url = f"{conn['base_url']}{path}?{urllib.parse.urlencode(query)}"
        req = urllib.request.Request(url, method="GET", headers={"x-api-key": conn["api_key"], **headers})
        last: Exception | None = None
        for attempt in range(1, FETCH_RETRIES + 1):
            try:
                with urllib.request.urlopen(req, timeout=LOG_TIMEOUT) as resp:
                    return resp.read().decode("utf-8", errors="replace")
            except urllib.error.HTTPError as e:
                if e.code < 500:
                    raise LogUnavailable(f"HTTP {e.code}") from e
                last = e
            except (http.client.HTTPException, OSError) as e:
                last = e
            if attempt < FETCH_RETRIES:
                time.sleep(2 * attempt)
        raise HarnessReadError(f"{path}: {last}")

    def get_text(key: str) -> str:
        if "token" not in state:
            state["token"] = raw(LOG_TOKEN_PATH, {"accountID": conn["account_id"]}, {}).strip()
        return raw(LOG_BLOB_PATH, {"accountID": conn["account_id"], "key": key},
                   {"X-Harness-Token": state["token"]})
    return get_text


def blob_to_text(blob: str) -> str:
    """Log-service NDJSON -> `[time] level: line` text; colour codes stripped."""
    out = []
    for raw_line in blob.splitlines():
        try:
            rec = json.loads(raw_line)
        except ValueError:
            out.append(ANSI_RX.sub("", raw_line))
            continue
        if not isinstance(rec, dict):
            continue
        level = rec.get("level") or "info"
        for line in ANSI_RX.sub("", str(rec.get("out") or "")).splitlines():
            out.append(f"[{rec.get('time', '')}] {level}: {line}")
    return "\n".join(out)


def _failure(node: dict) -> dict | None:
    fi = node.get("failureInfo") or {}
    if not fi.get("message") and not fi.get("failureTypeList"):
        return None
    return {"message": mask(str(fi.get("message") or ""))[:500], "types": list(fi.get("failureTypeList") or [])}


def fetch_logs(get, get_text, scope: dict, execution_id: str, base_url: str = "") -> tuple[dict, dict]:
    """Every node's status / stage / failure message from the execution graph, plus the log of the failed
    leaf steps only. One slow or expired log only blanks that step (`log_errors`), never the whole read."""
    raw = get(EXEC_GRAPH_PATH.format(id=execution_id),
              {"orgIdentifier": scope["org"], "projectIdentifier": scope["project"], "renderFullBottomGraph": "true"})
    data = raw.get("data") or {}
    summary = data.get("pipelineExecutionSummary") or {}
    nodes = ((data.get("executionGraph") or {}).get("nodeMap") or {})
    trig = summary.get("executionTriggerInfo") or {}
    pid = summary.get("pipelineIdentifier")
    url = (f"{base_url}/ng/account/{scope.get('account', '')}/all/orgs/{scope['org']}/projects/{scope['project']}"
           f"/pipelines/{pid}/deployments/{execution_id}/pipeline") if base_url else None
    doc: dict = {
        "source": "findings.py logs",
        "execution": {
            "pipeline": {"name": summary.get("name"), "identifier": pid},
            "execution": {"id": summary.get("planExecutionId") or execution_id, "status": summary.get("status"),
                          "run_sequence": summary.get("runSequence"), "trigger_type": trig.get("triggerType"),
                          "triggered_by": (trig.get("triggeredBy") or {}).get("identifier")},
            "openInHarness": url,
        },
        "all_step_logs": {},
        "log_errors": [],
    }
    for uuid, n in nodes.items():
        if not isinstance(n, dict):
            continue
        doc["all_step_logs"][uuid] = {
            "step_id": uuid, "name": n.get("name"), "identifier": n.get("identifier"), "status": n.get("status"),
            "step_type": n.get("stepType"), "base_fqn": n.get("baseFqn"), "failure": _failure(n),
            "log": "(not fetched)", "_key": n.get("logBaseKey")}
    entries = list(doc["all_step_logs"].values())
    fetched = 0
    leaves = failed_leaves(entries) if (summary.get("status") or "").lower() in FAILED else []
    for e in leaves:
        key = e.get("_key")
        if not key:
            e["log"] = "(no log key)"
            continue
        try:
            lines = blob_to_text(get_text(key)).splitlines()
            e["log"] = {"log_snippet": "\n".join(lines[-LOG_MAX_LINES:]), "total_lines": len(lines),
                        "truncated": len(lines) > LOG_MAX_LINES}
            fetched += 1
        except (LogUnavailable, HarnessReadError) as err:
            e["log"] = f"(log unavailable: {err})"
            doc["log_errors"].append(f"{e.get('identifier')}: {err}")
    for e in entries:
        e.pop("_key", None)
    needs_sto = any(is_sonar(e) or is_scan(e) for e in leaves)
    return doc, {"status": summary.get("status"), "steps": len(entries), "failed_steps": [e.get("identifier") for e in leaves],
                 "logs": fetched, "log_errors": doc["log_errors"], "needs_sto": needs_sto}


def _partition(p) -> tuple[list, int | None]:
    if not isinstance(p, dict):
        return [], None
    items = p.get("issues") if isinstance(p.get("issues"), list) else p.get("items") or []
    total = (p.get("pagination") or {}).get("totalItems", p.get("totalItems"))
    return items, total if isinstance(total, int) else None


def normalize_issues_page(raw: dict) -> dict:
    """Same shape as the MCP's pipeline_security_issue response, so `analyze` reads either."""
    old, old_total = _partition(raw.get("existing"))
    new, new_total = _partition(raw.get("new"))
    return {
        "items": [{**it, "_partition": "existing"} for it in old if isinstance(it, dict)]
                 + [{**it, "_partition": "new"} for it in new if isinstance(it, dict)],
        "existing_total": old_total if old_total is not None else len(old),
        "new_total": new_total if new_total is not None else len(new),
        "counts": raw.get("counts"),
    }


def fetch_sto(get, scope: dict, execution_id: str, page_size: int = PAGE_SIZE_MAX) -> tuple[dict, list[dict]]:
    """The execution's STO scan steps and every issue page (both partitions page independently)."""
    base = {"orgId": scope["org"], "projectId": scope["project"], "executionId": execution_id}
    raw_steps = get(STO_STEPS_PATH, base)
    steps = raw_steps.get("steps") if isinstance(raw_steps.get("steps"), list) else []
    steps_doc = {"items": steps, "total": len(steps)}
    size = max(1, min(int(page_size), PAGE_SIZE_MAX))
    pages: list[dict] = []
    # a page past a partition's last one is a 400, so each partition stays on its last page once done
    pn = po = 0
    for _ in range(MAX_PAGES):
        raw = get(STO_ISSUES_PATH, {**base, "pageNew": pn, "pageSizeNew": size,
                                    "pageExisting": po, "pageSizeExisting": size})
        pages.append(normalize_issues_page(raw))
        last_new = max(int(((raw.get("new") or {}).get("pagination") or {}).get("totalPages") or 1) - 1, 0)
        last_old = max(int(((raw.get("existing") or {}).get("pagination") or {}).get("totalPages") or 1) - 1, 0)
        if pn >= last_new and po >= last_old:
            break
        pn, po = min(pn + 1, last_new), min(po + 1, last_old)
    return steps_doc, pages


def write_new(path: str, obj) -> None:
    """Write JSON to a path that must not exist yet (append-only caller directories)."""
    p = Path(path)
    p.parent.mkdir(parents=True, exist_ok=True)
    with open(p, "x", encoding="utf-8") as fh:
        json.dump(obj, fh, ensure_ascii=False, indent=2)
        fh.write("\n")


def _connect():
    conn = _platform_paths().load_harness_connection()
    return conn, http_getter(conn), text_getter(conn)


def run_logs(a, get=None, get_text=None) -> int:
    if Path(a.out).exists():
        print(f"[findings] refusing to overwrite {a.out}: pick a new timestamped name", file=sys.stderr)
        return 2
    base_url, account = "", ""
    if get is None or get_text is None:
        try:
            conn, g, gt = _connect()
        except RuntimeError as e:
            print(f"[findings] {e}", file=sys.stderr)
            return 1
        get, get_text = get or g, get_text or gt
        base_url, account = conn["base_url"], conn["account_id"]
    started = time.time()
    try:
        doc, summary = fetch_logs(get, get_text, {"org": a.org, "project": a.project, "account": account},
                                  a.execution, base_url)
    except (HarnessReadError, StoUnavailable) as e:
        print(f"[findings] could not read the execution graph: {e}", file=sys.stderr)
        return 1
    write_new(a.out, doc)
    print(json.dumps({**summary, "seconds": round(time.time() - started, 1), "out": a.out}, ensure_ascii=False))
    return 0


def run_fetch(a, get=None) -> int:
    for out in (a.out_steps, a.out_issues):
        if Path(out).exists():
            print(f"[findings] refusing to overwrite {out}: pick a new timestamped name", file=sys.stderr)
            return 2
    if get is None:
        try:
            get = _connect()[1]
        except RuntimeError as e:
            print(f"[findings] {e}", file=sys.stderr)
            return 1
    try:
        steps_doc, pages = fetch_sto(get, {"org": a.org, "project": a.project}, a.execution, a.page_size)
        unavailable = None
    except StoUnavailable as e:
        unavailable = str(e)
        steps_doc, pages = {"items": [], "total": 0, "unavailable": unavailable}, \
            [{"items": [], "new_total": 0, "existing_total": 0, "unavailable": unavailable}]
    except HarnessReadError as e:
        print(f"[findings] could not read STO results: {e}", file=sys.stderr)
        return 1
    write_new(a.out_steps, steps_doc)
    write_new(a.out_issues, pages)
    issues, warnings = collect_issues(pages)
    print(json.dumps({"steps": steps_doc["total"], "pages": len(pages), "issues": len(issues),
                      "unavailable": unavailable, "warnings": warnings,
                      "out_steps": a.out_steps, "out_issues": a.out_issues}, ensure_ascii=False))
    return 0


# ---------------------------------------------------------------- cli
def write(path: str | None, text: str) -> None:
    if path:
        Path(path).parent.mkdir(parents=True, exist_ok=True)
        Path(path).write_text(text, encoding="utf-8")


def main(argv=None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    lg = sub.add_parser("logs", help="read the execution graph + the failed steps' logs (read-only)")
    fe = sub.add_parser("fetch", help="read the execution's STO steps + issues (read-only; Sonar / scan failures)")
    for p in (lg, fe):
        p.add_argument("--execution", required=True, help="planExecutionId")
        p.add_argument("--org", required=True)
        p.add_argument("--project", required=True)
    lg.add_argument("--out", required=True)
    fe.add_argument("--out-steps", required=True)
    fe.add_argument("--out-issues", required=True)
    fe.add_argument("--page-size", type=int, default=PAGE_SIZE_MAX)
    an = sub.add_parser("analyze", help="saved responses -> failure triage JSON (+ markdown)")
    an.add_argument("--diagnose", required=True, help="the `logs` output")
    an.add_argument("--issues", help="`fetch` issues (needed for a Sonar / scan failure)")
    an.add_argument("--steps", help="`fetch` steps")
    an.add_argument("--previous", help="the previous round's triage JSON (re-run check)")
    an.add_argument("--out-json")
    an.add_argument("--out-md")
    a = ap.parse_args(argv)
    if a.cmd == "logs":
        return run_logs(a)
    if a.cmd == "fetch":
        return run_fetch(a)
    r = analyze(a)
    write(a.out_json, json.dumps(r, ensure_ascii=False, indent=2) + "\n")
    write(a.out_md, render(r))
    print(json.dumps({"verdict": r["verdict"], "card_line": r["card_line"], "dev_fixable": r["dev_fixable"],
                      "failures": [f"{f['id']} {f['step']} {f['category']}" for f in r["failures"]],
                      "needs_sto": r["needs_sto"], "warnings": r["warnings"]}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
