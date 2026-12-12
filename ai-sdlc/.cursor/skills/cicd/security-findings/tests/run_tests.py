#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Offline tests for security-findings/scripts/findings.py (stdlib unittest, no network).

Fixtures are built in code: synthetic execution graphs and log lines shaped after real failed CMS
executions (2026-11: MBY-CICD-FE #87 TS6305, Campaign-Renderer #44 TS6133, cncms-CICD-Migration #284
invalid tag, CN Console Unified #48 sign_image permission denied, CN Console Single Env Deploy #78 CD).
Names, paths and values are made up.

Run: python .cursor/skills/cicd/security-findings/tests/run_tests.py
"""
import argparse
import json
import os
import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "scripts"))
import findings as sf  # noqa: E402

CI = "pipeline.stages.CI"
BUILD = CI + ".spec.execution.steps.push.steps.Docker_Build_and_Push.steps.Build_and_Push"
LINT = CI + ".spec.execution.steps.build.steps.dockerfile_lint"
UT = CI + ".spec.execution.steps.build.steps.unit_test.steps.run_tests"
SONAR = CI + ".spec.execution.steps.security_scans.steps.Sonarqube_Scan"
MAIL = CI + ".spec.execution.steps.security_scans.steps.cap_send_email"

TS6305 = ("#11 80.34 src/app/auth.ts(1,39): error TS6305: Output file '/app/libs/x/dist/index.d.ts' "
          "has not been built from source file '/app/libs/x/src/index.ts'.")
TS7006 = "#11 80.34 src/cms/refresh.ts(18,6): error TS7006: Parameter 'track' implicitly has an 'any' type."
TAIL = ["#11 80.35 Failed to type check.", "#11 80.50 [ELIFECYCLE] Command failed with exit code 1.",
        "  34 | >>>   pnpm i --frozen-lockfile --ignore-scripts && \\",
        "ERROR: failed to build: failed to solve: process \"/bin/sh -c set -eu; pnpm run build\"",
        "WARNING: current commit information was not captured by the build: failed to read current commit "
        "information with git rev-parse --is-inside-work-tree",
        "#7 ERROR: failed to configure registry cache importer: pull access denied"]


def node(ident, fqn, status="Success", step_type="Run", log=None, message=None, types=None):
    e = {"identifier": ident, "name": ident, "status": status, "step_type": step_type, "base_fqn": fqn,
         "failure": {"message": message, "types": types or []} if message else None, "log": "(not fetched)"}
    if log is not None:
        e["log"] = {"log_snippet": "\n".join(f"[t] info: {l}" for l in log)}
    return e


def graph(*steps, status="Failed", stage_type="IntegrationStageStepPMS", stage="CI"):
    fqn_stage = f"pipeline.stages.{stage}"
    nodes = [node(stage, fqn_stage, status, stage_type),
             node("execution", fqn_stage + ".spec.execution", status, "NG_EXECUTION")] + list(steps)
    return {"execution": {"pipeline": {"name": "P"},
                          "execution": {"id": "EX", "status": status, "run_sequence": 87},
                          "openInHarness": "https://h/x"},
            "all_step_logs": {str(i): n for i, n in enumerate(nodes)}, "log_errors": []}


def tmp(obj):
    fd, p = tempfile.mkstemp(suffix=".json")
    with os.fdopen(fd, "w", encoding="utf-8") as fh:
        json.dump(obj, fh)
    return p


def run(diag, **kw):
    a = dict(diagnose=tmp(diag), issues=None, steps=None, previous=None)
    a.update(kw)
    return sf.analyze(argparse.Namespace(**a))


def build_fail(lines):
    group = node("Docker_Build_and_Push", BUILD.rsplit(".steps.", 1)[0], "Failed", "STEP_GROUP")
    return graph(group, node("Build_and_Push", BUILD, "Failed", "BuildAndPushDockerRegistry", lines, "exit status 1",
                             ["APPLICATION_ERROR"]))


class Verdict(unittest.TestCase):
    def test_success_is_not_triaged(self):
        r = run(graph(node("Build_and_Push", BUILD), status="Success"))
        self.assertEqual((r["verdict"], r["failures"]), ("not_failed", []))

    def test_no_graph_is_unavailable(self):
        self.assertEqual(run({})["verdict"], "unavailable")

    def test_only_the_leaf_step_is_reported(self):
        r = run(build_fail([TS6305]))
        self.assertEqual([f["step"] for f in r["failures"]], ["Build_and_Push"])
        self.assertEqual(r["verdict"], "build_failed")
        self.assertIn("CI › Build_and_Push", r["card_line"])

    def test_cd_stage_failure_is_deploy_and_not_dev_fixable(self):
        d = graph(node("K8sDryRun", "pipeline.stages.Migrate_0.spec.execution.steps.K8sDryRun", "Failed",
                       "K8sDryRun", message="Ref origin/v1 cannot be resolved"),
                  stage="Migrate_0", stage_type="DeploymentStage")
        r = run(d)
        self.assertEqual((r["verdict"], r["failures"][0]["category"], r["dev_fixable"]), ("deploy_failed", "deploy", 0))
        self.assertIn("cannot be resolved", r["failures"][0]["message"])

    def test_notification_failure_is_not_a_build_failure(self):
        d = build_fail([TS6305])
        d["all_step_logs"]["m"] = node("cap_send_email", MAIL, "Failed", "Run")
        r = run(d)
        self.assertEqual([f["step"] for f in r["failures"]], ["Build_and_Push"])
        self.assertTrue(any("cap_send_email" in n for n in r["notes"]))


class Categories(unittest.TestCase):
    def cat(self, lines, **kw):
        return run(build_fail(lines), **kw)["failures"][0]

    def test_compile_ts_with_locations_codes_and_hints(self):
        f = self.cat([TS6305, TS7006] + TAIL)
        self.assertEqual((f["category"], f["fixable"]), ("compile", "dev"))
        self.assertEqual(f["codes"], {"TS6305": 1, "TS7006": 1})
        self.assertIn("build order", f["code_hints"]["TS6305"])
        self.assertEqual((f["locations"][0]["file"], f["locations"][0]["line"]), ("src/app/auth.ts", 1))
        self.assertIn("/app/libs/x/dist/index.d.ts", f["locations"][0]["message"])   # paths are not masked
        self.assertTrue(any(">>>" in l for l in f["failing_instruction"]))

    def test_noise_lines_do_not_decide(self):
        # the registry-cache "pull access denied" line is a non-fatal warning; the TS error decides
        self.assertEqual(self.cat(TAIL[-1:] + [TS7006, "Failed to type check."])["category"], "compile")
        self.assertFalse(any("cache importer" in l for l in self.cat(TAIL + [TS7006])["evidence"]))

    def test_next_build_type_error(self):
        f = self.cat(["./src/app/page.tsx:12:5", "Type error: Property 'x' does not exist", "Failed to compile."])
        self.assertEqual(f["category"], "compile")
        self.assertEqual(f["locations"][0]["file"], "./src/app/page.tsx")

    def test_unit_test_group(self):
        d = graph(node("run_tests", UT, "Failed", "Run", [" FAIL  src/a.test.ts > adds", "Tests  1 failed | 9 passed"],
                       "exit status 1"))
        f = run(d)["failures"][0]
        self.assertEqual((f["category"], f["local_check"]), ("unit_test", "unit-test-runner"))
        self.assertEqual(f["locations"][0]["file"], "src/a.test.ts")

    def test_lint(self):
        f = self.cat(["/app/src/a.ts", "  3:7  error  'x' is assigned a value but never used  no-unused-vars",
                      "✖ 1 problem (1 error, 0 warnings)"])
        self.assertEqual(f["category"], "lint")
        self.assertEqual(f["locations"][0]["code"], "no-unused-vars")

    def test_dependency_vs_registry_auth(self):
        self.assertEqual(self.cat(["ERR_PNPM_OUTDATED_LOCKFILE Cannot install with frozen-lockfile"])["category"],
                         "dependency_install")
        f = self.cat(["npm ERR! code E401", "npm ERR! Unable to authenticate"])
        self.assertEqual((f["category"], f["fixable"]), ("registry_auth", "human"))

    def test_docker_build(self):
        f = self.cat(['ERROR: failed to solve: failed to compute cache key: "/dist": not found'])
        self.assertEqual(f["category"], "docker_build")

    def test_invalid_tag_names_the_bad_value(self):
        f = self.cat(['ERROR: failed to build: invalid tag "registry.example.com/team-docker/app:feat/x-1": '
                      'invalid reference format'])
        self.assertEqual((f["category"], f["fixable"]), ("pipeline_input", "human"))
        self.assertTrue(any("`feat/x-1` contains '/'" in n for n in f["notes"]))

    def test_infra_from_failure_type(self):
        d = build_fail([])
        step = next(e for e in d["all_step_logs"].values() if e["identifier"] == "Build_and_Push")
        step["failure"] = {"message": "Timed out", "types": ["TIMEOUT_ERROR"]}
        step["log"] = "(not fetched)"
        f = run(d)["failures"][0]
        self.assertEqual(f["category"], "infra")
        self.assertTrue(any("no log" in n for n in f["notes"]))

    def test_permission_denied_signing_is_registry_auth(self):
        self.assertEqual(self.cat(["Error: signing [img]: transit: failed to sign payload", "* permission denied",
                                   "error: unauthorized"])["category"], "registry_auth")

    def test_unknown(self):
        self.assertEqual(self.cat(["something odd happened"])["category"], "unknown")

    def test_hadolint_lists_errors_only(self):
        d = graph(node("dockerfile_lint", LINT, "Failed", "Run",
                       ["Dockerfile:3 DL3007 warning: Using latest", "Dockerfile:9 DL3002 error: Last USER is root"],
                       "exit status 1"))
        f = run(d)["failures"][0]
        self.assertEqual(f["category"], "dockerfile_lint")
        self.assertEqual([l["code"] for l in f["locations"]], ["DL3002"])


# ---- Sonar simulation -------------------------------------------------------------------------------
# The log tail is shaped after the real STO Sonar plugin output of an MBY-CICD-FE run (2026-11, the
# `Scan Results` block and the `fail_on_severity` line); counts, keys and URLs are made up.
SONAR_OK_HEAD = ["INFO  ANALYSIS SUCCESSFUL, you can find the results at: "
                 "https://sonar.example.com/dashboard?id=team.proj.app&branch=feat-ai/X-1",
                 "INFO  EXECUTION SUCCESS", "Getting Quality Gate information...",
                 "Failed to get Quality Gate information from API..."]


def sonar_log(critical=0, high=0, policy=0, reached=None):
    reached = critical > 0 if reached is None else reached
    tail = "this threshold was reached" if reached else "but this threshold was not reached."
    return SONAR_OK_HEAD + [
        "Scan Results: {", '    "jobId": "J1",', '    "status": "Succeeded",',
        f'    "ExternalPolicyFailures": {policy},', f'    "NewCritical": {critical},',
        f'    "Critical": {critical},', f'    "High": {high},', '    "Info": 1,', "}",
        f"fail_on_severity is set to critical, {tail}"]


def sonar_fail(log=None, message="exit status 1", types=None, status="Failed"):
    return graph(node("Sonarqube_Scan", SONAR, status, "Sonarqube",
                      sonar_log() if log is None else log, message, types or ["APPLICATION_ERROR"]),
                 status=status)


def sto(rows, with_steps=True):
    """rows: (severityCode, scanId, type). S1 = the Sonar scan, A1 = Aqua (same execution)."""
    steps = {"items": [{"scanId": "S1", "scanTool": "sonarqube"}, {"scanId": "A1", "scanTool": "aqua-security"}]
             if with_steps else []}
    items = [{"id": f"I{i}", "key": f"sonar:rule:{i}", "title": f"issue {i}", "severityCode": sev, "type": typ,
              "scanId": scan, "numOccurrences": 2, "openInHarness": f"https://h/issue/{i}"}
             for i, (sev, scan, typ) in enumerate(rows)]
    return tmp(steps), tmp({"items": items, "new_total": len(items), "existing_total": 0})


def sonar_case(log=None, rows=None, with_steps=True, **kw):
    d = sonar_fail(log, **kw)
    if rows is None:
        return run(d)
    st, iss = sto(rows, with_steps)
    return run(d, steps=st, issues=iss)


class Sonar(unittest.TestCase):
    """Simulated Sonar failures: BLOCKER vs Quality Gate vs scanner error, with and without STO."""

    def test_blocker_from_sto_only_counts_the_sonar_scans_critical(self):
        r = sonar_case(sonar_log(critical=1, high=4),
                       rows=[("Critical", "S1", "SAST"), ("High", "S1", "SAST"), ("Critical", "A1", "SCA")])
        f = r["failures"][0]
        self.assertEqual((f["category"], f["fixable"]), ("sonar_blocker", "dev"))
        self.assertEqual([b["key"] for b in f["sonar_blockers"]], ["sonar:rule:0"])   # STO High (= Sonar CRITICAL) and Aqua out
        self.assertEqual(f["sonar_blockers"][0]["link"], "https://h/issue/0")
        self.assertFalse(r["needs_sto"])

    def test_sonar_critical_alone_does_not_make_a_blocker(self):
        # SonarQube CRITICAL arrives as STO High: below fail_on_severity critical -> the gate policy failed
        f = sonar_case(sonar_log(critical=0, high=7, policy=1), message="Policy Sonarqube_Quality_Gate failed",
                       rows=[("High", "S1", "SAST")] * 3)["failures"][0]
        self.assertEqual(f["category"], "sonar_quality_gate")
        self.assertEqual(f["sonar_blockers"], [])
        self.assertTrue(any("Quality_Gate policy failed" in n for n in f["notes"]))

    def test_blocker_from_log_counts_without_sto_asks_for_fetch(self):
        r = sonar_case(sonar_log(critical=2))
        f = r["failures"][0]
        self.assertEqual((f["category"], f["sonar"]["critical"], f["sonar"]["threshold_reached"]),
                         ("sonar_blocker", 2, True))
        self.assertTrue(r["needs_sto"])
        self.assertTrue(any("2 BLOCKER" in n and "findings.py fetch" in n for n in f["notes"]))

    def test_quality_gate_from_log_without_sto(self):
        r = sonar_case(sonar_log(critical=0, policy=1), message="Policy evaluation failed")
        self.assertEqual(r["failures"][0]["category"], "sonar_quality_gate")
        self.assertFalse(r["needs_sto"])            # nothing STO could add: the gate detail is on the dashboard

    def test_nothing_known_asks_for_fetch(self):
        r = sonar_case(["something"], message="exit status 1")
        self.assertEqual(r["failures"][0]["category"], "sonar_quality_gate")
        self.assertTrue(r["needs_sto"])

    def test_without_sto_step_list_other_scanners_types_are_excluded(self):
        f = sonar_case(sonar_log(critical=1), with_steps=False,
                       rows=[("Critical", "X", "SCA"), ("Critical", "X", "SECRET"), ("Critical", "X", "SAST")]
                       )["failures"][0]
        self.assertEqual([b["type"] for b in f["sonar_blockers"]], ["SAST"])

    def test_scanner_failure_and_timeout_are_infra(self):
        f = sonar_case(["ERROR Error during SonarScanner execution", "EXECUTION FAILURE"], rows=[])["failures"][0]
        self.assertEqual((f["category"], f["fixable"]), ("infra", "human"))
        f = sonar_case(sonar_log(), rows=[], message="Timed out", types=["TIMEOUT_ERROR"])["failures"][0]
        self.assertEqual(f["category"], "infra")

    def test_dashboard_and_counts_in_report(self):
        r = sonar_case(sonar_log(critical=1, high=3), rows=[("Critical", "S1", "SAST")])
        md = sf.render(r)
        self.assertIn("https://sonar.example.com/dashboard?id=team.proj.app", md)
        self.assertIn("BLOCKER (STO Critical) 1", md)
        self.assertIn("| `issue 0` |", md)
        self.assertIn("Sonar BLOCKER", r["card_line"])

    def test_successful_sonar_run_is_not_triaged(self):
        # threshold not reached, step Success -> nothing to fix, whatever STO holds
        r = sonar_case(sonar_log(high=9), rows=[("High", "S1", "SAST")], status="Success")
        self.assertEqual((r["verdict"], r["failures"]), ("not_failed", []))

    def test_rerun_after_fixing_blockers(self):
        prev = sonar_case(sonar_log(critical=2), rows=[("Critical", "S1", "SAST"), ("Critical", "S1", "BUG")])
        d = sonar_fail(sonar_log(critical=1))
        st, iss = sto([("Critical", "S1", "BUG")])
        vp = run(d, steps=st, issues=iss, previous=tmp(prev))["vs_previous"]
        self.assertEqual((len(vp["resolved"]), len(vp["remaining"]), vp["new"]), (1, 1, []))


class Rerun(unittest.TestCase):
    def test_compare_resolved_remaining_new(self):
        prev = run(build_fail([TS6305, TS7006]))
        cur = run(build_fail([TS7006, "#1 src/b.ts(2,1): error TS2304: Cannot find name 'y'."]), previous=tmp(prev))
        vp = cur["vs_previous"]
        self.assertEqual(len(vp["resolved"]), 1)
        self.assertTrue(any("TS7006" in k for k in vp["remaining"]))
        self.assertTrue(any("TS2304" in k for k in vp["new"]))

    def test_rerun_success_resolves_all(self):
        prev = run(build_fail([TS6305]))
        cur = run(graph(status="Success"), previous=tmp(prev))
        self.assertEqual((cur["verdict"], len(cur["vs_previous"]["resolved"]), cur["vs_previous"]["remaining"]),
                         ("not_failed", 1, []))


class Safety(unittest.TestCase):
    def test_mask(self):
        self.assertEqual(sf.mask("token=abcdef123456"), "token=***")
        self.assertNotIn("abcdef123456", sf.mask("Authorization: Bearer abcdef123456"))
        self.assertIn("***", sf.mask("x aB3" + "kZ9q" * 8))
        self.assertEqual(sf.mask("/app/libs/campaigns/mby-components/src/index.tsx"),
                         "/app/libs/campaigns/mby-components/src/index.tsx")

    def test_secret_in_log_never_written(self):
        r = run(build_fail([TS7006, "error: password=hunter2secret leaked", "npm_token=Zq8xY2wV7uT6sR5qP4oN3mL2"]))
        blob = json.dumps(r) + sf.render(r)
        self.assertNotIn("hunter2secret", blob)
        self.assertNotIn("Zq8xY2wV7uT6sR5qP4oN3mL2", blob)


class Logs(unittest.TestCase):
    """`logs` with fake GETs: no network. Shapes follow the live execution graph + log-service blob."""

    @staticmethod
    def raw_node(ident, fqn, status="Success", step_type="Run", msg=None):
        return {"identifier": ident, "name": ident, "status": status, "stepType": step_type, "baseFqn": fqn,
                "logBaseKey": f"acct/p/1/-EX/{ident}",
                "failureInfo": {"message": msg, "failureTypeList": ["APPLICATION_ERROR"]} if msg else {}}

    def fake(self, status="Failed", fail_log=False):
        n = {"a": self.raw_node("CI", CI, status, "IntegrationStageStepPMS", "exit status 1"),
             "b": self.raw_node("Docker_Build_and_Push", BUILD.rsplit(".steps.", 1)[0], status, "STEP_GROUP"),
             "c": self.raw_node("Build_and_Push", BUILD, status, "BuildAndPushDockerRegistry", "exit status 1"),
             "d": self.raw_node("dockerfile_lint", LINT)}
        calls = []

        def get(path, query):
            calls.append(path)
            return {"data": {"pipelineExecutionSummary": {"name": "P", "pipelineIdentifier": "p", "status": status,
                                                          "runSequence": 44, "planExecutionId": "EX"},
                             "executionGraph": {"nodeMap": n}}}

        def get_text(key):
            calls.append(key)
            if fail_log:
                raise sf.HarnessReadError("timed out")
            return "\n".join(json.dumps({"level": "info", "out": l + "\n", "time": "t"}) for l in [TS6305] + TAIL)
        return get, get_text, calls

    def logs(self, d, **kw):
        get, get_text, calls = self.fake(**kw)
        a = argparse.Namespace(execution="EX", org="o", project="p", out=str(Path(d, "in", "diag.json")))
        return sf.run_logs(a, get, get_text), a.out, calls

    def test_reads_only_the_failed_leaf_log_and_feeds_analyze(self):
        with tempfile.TemporaryDirectory() as d:
            rc, out, calls = self.logs(d)
            self.assertEqual(rc, 0)
            r = sf.analyze(argparse.Namespace(diagnose=out, issues=None, steps=None, previous=None))
        self.assertEqual([c for c in calls if c.startswith("acct/")], ["acct/p/1/-EX/Build_and_Push"])
        self.assertEqual((r["failures"][0]["category"], r["execution"]["build"]), ("compile", 44))

    def test_success_reads_no_log(self):
        with tempfile.TemporaryDirectory() as d:
            rc, _out, calls = self.logs(d, status="Success")
        self.assertEqual((rc, [c for c in calls if c.startswith("acct/")]), (0, []))

    def test_one_failed_log_is_recorded_not_fatal(self):
        with tempfile.TemporaryDirectory() as d:
            rc, out, _ = self.logs(d, fail_log=True)
            doc = json.loads(Path(out).read_text())
            r = sf.analyze(argparse.Namespace(diagnose=out, issues=None, steps=None, previous=None))
        self.assertEqual((rc, doc["log_errors"]), (0, ["Build_and_Push: timed out"]))
        self.assertTrue(any("step log not read" in n for n in r["notes"]))

    def test_graph_unreadable_writes_nothing(self):
        def broken(path, query):
            raise sf.HarnessReadError("timed out")
        with tempfile.TemporaryDirectory() as d:
            a = argparse.Namespace(execution="EX", org="o", project="p", out=str(Path(d, "diag.json")))
            self.assertEqual(sf.run_logs(a, broken, lambda k: ""), 1)
            self.assertFalse(Path(a.out).exists())

    def test_never_overwrites(self):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d, "diag.json")
            p.write_text("keep")
            a = argparse.Namespace(execution="EX", org="o", project="p", out=str(p))
            self.assertEqual(sf.run_logs(a, *self.fake()[:2]), 2)
            self.assertEqual(p.read_text(), "keep")


class Fetch(unittest.TestCase):
    @staticmethod
    def fake_get(n_new=45, n_old=1, calls=None):
        def get(path, query):
            if calls is not None:
                calls.append((path, dict(query)))
            if path == sf.STO_STEPS_PATH:
                return {"steps": [{"scanId": "S1", "scanTool": "sonarqube"}]}

            def part(n, page, size, prefix):
                pages = max((n + size - 1) // size, 1)
                if page > pages - 1:
                    raise sf.HarnessReadError("HTTP 400 on issues")   # what the live API does
                rows = [{"id": f"{prefix}{i}", "key": f"k{i}", "severityCode": "Critical", "scanId": "S1"}
                        for i in range(page * size, min(n, (page + 1) * size))]
                return {"issues": rows, "pagination": {"totalPages": pages, "totalItems": n}}
            return {"new": part(n_new, query["pageNew"], query["pageSizeNew"], "N"),
                    "existing": part(n_old, query["pageExisting"], query["pageSizeExisting"], "E")}
        return get

    def ns(self, d):
        return argparse.Namespace(execution="EX", org="o", project="p", out_steps=str(Path(d, "s.json")),
                                  out_issues=str(Path(d, "i.json")), page_size=20)

    def test_paginates_partitions_independently(self):
        calls = []
        with tempfile.TemporaryDirectory() as d:
            a = self.ns(d)
            self.assertEqual(sf.run_fetch(a, self.fake_get(calls=calls)), 0)
            issues, warnings = sf.collect_issues(json.loads(Path(a.out_issues).read_text()))
        self.assertEqual((len(issues), warnings), (46, []))
        self.assertEqual([q["pageExisting"] for p, q in calls if p == sf.STO_ISSUES_PATH], [0, 0, 0])

    def test_sto_unavailable_is_saved(self):
        def denied(path, query):
            raise sf.StoUnavailable("HTTP 403")
        with tempfile.TemporaryDirectory() as d:
            a = self.ns(d)
            self.assertEqual(sf.run_fetch(a, denied), 0)
            r = run(sonar_fail(), steps=a.out_steps, issues=a.out_issues)
        self.assertTrue(any("unavailable" in w for w in r["warnings"]))
        self.assertEqual(r["failures"][0]["category"], "sonar_quality_gate")

    def test_read_error_writes_nothing(self):
        def broken(path, query):
            raise sf.HarnessReadError("timed out")
        with tempfile.TemporaryDirectory() as d:
            a = self.ns(d)
            self.assertEqual(sf.run_fetch(a, broken), 1)
            self.assertFalse(Path(a.out_steps).exists())


class Cli(unittest.TestCase):
    def test_analyze_writes_files(self):
        with tempfile.TemporaryDirectory() as d:
            j, m = Path(d, "o", "t.json"), Path(d, "o", "t.md")
            rc = sf.main(["analyze", "--diagnose", tmp(build_fail([TS6305])), "--out-json", str(j), "--out-md", str(m)])
            self.assertEqual(rc, 0)
            self.assertEqual(json.loads(j.read_text())["verdict"], "build_failed")
            self.assertIn("## B1", m.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main(verbosity=1)
