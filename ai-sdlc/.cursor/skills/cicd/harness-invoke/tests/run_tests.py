#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Offline tests for harness-invoke/scripts/preset_trigger.py and stage_run.py (stdlib unittest, no network).

The templates below are the live runtime-input templates of the two registered
presets' pipelines (read 2026-11-10), so the rendered payload is exactly what a
real `harness_execute run` receives. Harness and the MCP config are replaced by
fakes; sensitive-data-guard's real scan.py runs on the written records.

Run: python .cursor/skills/cicd/harness-invoke/tests/run_tests.py
"""
import importlib.util
import io
import json
import sys
import tempfile
import unittest
from contextlib import redirect_stdout
from pathlib import Path

HERE = Path(__file__).resolve().parent
_spec = importlib.util.spec_from_file_location("preset_trigger", HERE.parent / "scripts" / "preset_trigger.py")
pt = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(pt)

STG = "https://interceptor-stg.csh.marriott.com.cn/v1/graph"

PROFILE = f"""\
mcp:
  github:
    repos:                             # comment
      ios:     {{ repo: cnexperience/ios-dragon-app,     base: develop }}
      android: {{ repo: cnexperience/android-dragon-app, base: dev }}
  harness:
    base_url: https://marriott.harness.io   # url keeps its colon
    org_id: cnexperience
    project_id: cnmobile
    pipelines:
      - {{ id: iOS_Dragon_App_Testflight_Dev, platform: ios, env: dev, usage: testflight, repo: ios-dragon-app }}
      - {{ id: Android_Adhoc_Build, platform: android, env: test, usage: adhoc, repo: android-dragon-app }}
      - {{ id: Some_Prod_Build, platform: ios, env: prod, repo: ios-dragon-app }}
    allowed_envs: [dev, test]
    build_backend_exceptions:
      - {{ pipeline: Android_Adhoc_Build, input: flavor, values: [Stg], backend: stg }}
      - {{ pipeline: iOS_Dragon_App_Testflight_Dev, input: API_BASE_URL, values: ["{STG}"], backend: stg }}
    default_presets:
      - {{ id: android-stg, pipeline: Android_Adhoc_Build, label: "Android STG 测试包", inputs: {{ flavor: Stg, variant: release, LOCALCMS_PREVIEWSECRET: "" }} }}
      - {{ id: ios-stg, pipeline: iOS_Dragon_App_Testflight_Dev, label: "iOS STG TestFlight 包", hint: "QA 日常使用", inputs: {{ API_BASE_URL: "{STG}", MARKETING_VERSION: "", LOCALCMS_PREVIEWSECRET: "" }} }}
      - {{ id: prod-env, pipeline: Some_Prod_Build, label: "x", inputs: {{}} }}
    poll:
      mode: server_wait
code:
  languages: [swift]
"""

IOS_TEMPLATE = """\
pipeline:
  identifier: iOS_Dragon_App_Testflight_Dev
  template:
    templateInputs:
      properties:
        ci:
          codebase:
            build: <+input>
      stages:
        - stage:
            identifier: Build
            type: CI
            spec:
              execution:
                steps:
                  - step:
                      identifier: Apply_Appdome
                      type: Run
                      spec:
                        envVariables:
                          APPDOME_IOS_FS_ID: <+input>.default(46b1c597-79b1-4efd-ab59-d58462c402d5)
            variables:
              - name: MARKETING_VERSION
                type: String
                value: <+input>
      variables:
        - name: API_BASE_URL
          type: String
          value: "<+input>.default(https://gatewaydsaptst1.marriott.com/v1/graph).selectOneFrom(https://interceptor-stg.csh.marriott.com.cn/v1/graph,https://interceptor-perf.marriott.com.cn/v1/graph,https://gatewaydsaptst1.marriott.com/v1/graph,https://gatewaydsapstg1.marriott.com/v1/graph)"
        - name: LOCALCMS_PREVIEWSECRET
          type: String
          value: <+input>
        - name: applyAppdome
          type: String
          value: "<+input>.default(false).selectOneFrom(true,false)"
        - name: uploadTo
          type: String
          value: "<+input>.default(Artifactory,TestFlight).selectManyFrom(Artifactory,TestFlight)"
"""

ANDROID_TEMPLATE = """\
pipeline:
  identifier: Android_Adhoc_Build
  properties:
    ci:
      codebase:
        build: <+input>
  stages:
    - stage:
        identifier: Build_Adhoc_APK
        type: CI
        spec:
          execution:
            steps:
              - step:
                  identifier: Gather_Build_Parameters
                  type: Run
                  spec:
                    envVariables:
                      flavor: "<+input>.default(Tst).allowedValues(Tst,Tst2,Uat2,Stg,Perf,Prod)"
                      variant: "<+input>.default(debug).allowedValues(debug,release)"
                      appdomeFusionSet: "<+input>.default(LLE).allowedValues(LLE,Prod)"
  variables:
    - name: appdomeProdFusionSetId
      type: String
      value: <+input>.default(6dc3f7b8-baa5-4705-87ba-a6b34af6f71f)
    - name: apiClientId
      type: String
      value: "<+input>.default(marriott_android).selectOneFrom(cn_marriott_android,marriott_android)"
    - name: LOCALCMS_PREVIEWSECRET
      type: String
      value: <+input>
"""

CI_PIPELINE = "pipeline:\n  stages:\n    - stage:\n        type: Custom\n        environmentRef: ios_appdome_uat\n    - stage:\n        type: CI\n"
CD_PIPELINE = CI_PIPELINE + "    - stage:\n        type: Deployment\n"


def profile(text=PROFILE):
    with tempfile.TemporaryDirectory() as tmp:
        path = Path(tmp) / "app-test.yaml"
        path.write_text(text, encoding="utf-8")
        return pt.load_profile(path)


def stop_code(fn, *args):
    try:
        fn(*args)
    except pt.Stop as stop:
        return stop.code, stop.reason
    return None, None


class FlowTest(unittest.TestCase):
    def test_nested_flow_with_urls(self):
        value = pt.parse_flow(f'{{ id: a, inputs: {{ U: "{STG}", E: "" }}, values: [Stg, "x,y"], n: null }}')
        self.assertEqual(value, {"id": "a", "inputs": {"U": STG, "E": ""}, "values": ["Stg", "x,y"], "n": None})

    def test_strip_comment_keeps_quoted_hash(self):
        self.assertEqual(pt.strip_comment('a: "x # y"   # note'), 'a: "x # y"')

    def test_load_profile(self):
        p = profile()
        self.assertEqual(p["scope"]["base_url"], "https://marriott.harness.io")
        self.assertEqual(p["allowed_envs"], ["dev", "test"])
        self.assertEqual(len(p["pipelines"]), 3)
        self.assertEqual(p["presets"][1]["inputs"]["API_BASE_URL"], STG)
        self.assertEqual(p["exceptions"][1]["values"], [STG])
        self.assertEqual(p["repos"]["android"]["base"], "dev")


class TemplateTest(unittest.TestCase):
    def test_slots(self):
        _, slots = pt.parse_template(IOS_TEMPLATE)
        self.assertEqual(set(slots), {"branch", "APPDOME_IOS_FS_ID", "MARKETING_VERSION", "API_BASE_URL",
                                      "LOCALCMS_PREVIEWSECRET", "applyAppdome", "uploadTo"})
        self.assertEqual(slots["branch"]["kind"], "codebase")
        self.assertIsNone(slots["MARKETING_VERSION"]["default"])
        self.assertEqual(slots["uploadTo"]["default"], "Artifactory,TestFlight")
        self.assertTrue(slots["uploadTo"]["multi"])
        self.assertIn(STG, slots["API_BASE_URL"]["allowed"])

    def test_duplicate_name_is_drift(self):
        code, _ = stop_code(pt.parse_template, IOS_TEMPLATE + "        - name: uploadTo\n          value: <+input>\n")
        self.assertEqual(code, pt.EXIT_DRIFT)


class EvaluateTest(unittest.TestCase):
    def test_ios_preset_payload(self):
        r = pt.evaluate(profile(), "ios-stg", "develop", IOS_TEMPLATE, CI_PIPELINE)
        self.assertEqual(r["scope"]["verdict"], "in_scope")
        self.assertIn("API_BASE_URL", r["scope"]["backend_exception"])
        self.assertEqual(r["branch_check"], "baseline")
        self.assertEqual(r["defaults"], {"APPDOME_IOS_FS_ID": "46b1c597-79b1-4efd-ab59-d58462c402d5",
                                         "applyAppdome": "false", "uploadTo": "Artifactory,TestFlight"})
        payload = r["run_args"]["inputs"]
        self.assertNotIn("<+input>", payload)
        self.assertIn('            build:\n              type: branch\n              spec:\n                branch: "develop"',
                      payload)
        self.assertIn(f'          value: "{STG}"', payload)
        self.assertIn('                value: ""', payload)
        self.assertEqual(r["run_args"]["wait"], False)
        self.assertEqual(r["run_args"]["resource_id"], "iOS_Dragon_App_Testflight_Dev")

    def test_option_label_carries_hint(self):
        p = profile()
        r = pt.evaluate(p, "ios-stg", "develop", IOS_TEMPLATE, CI_PIPELINE)
        self.assertEqual(r["option_label"], "Use default: iOS STG TestFlight 包（QA 日常使用）")
        summary = pt.summary_markdown(r)
        self.assertIn("| Usage | QA 日常使用 |", summary)
        self.assertIn("Use default: iOS STG TestFlight 包（QA 日常使用）", summary)
        no_hint = pt.evaluate(p, "android-stg", "dev", ANDROID_TEMPLATE, "pipeline:\n  stages:\n    - stage:\n        type: CI\n")
        self.assertEqual(no_hint["option_label"], "Use default: Android STG 测试包")
        self.assertNotIn("| Usage |", pt.summary_markdown(no_hint))

    def test_android_preset_and_branch_checks(self):
        p = profile()
        r = pt.evaluate(p, "android-stg", "feature/x", ANDROID_TEMPLATE, "pipeline:\n  stages:\n    - stage:\n        type: CI\n")
        self.assertEqual(r["branch_check"], "needs_check")
        self.assertEqual(r["defaults"]["appdomeFusionSet"], "LLE")
        self.assertIn('flavor: "Stg"', r["run_args"]["inputs"])
        self.assertIsNone(pt.evaluate(p, "android-stg", None, ANDROID_TEMPLATE, "")["run_args"])

    def test_drift(self):
        p = profile()
        missing = IOS_TEMPLATE.replace("        - name: LOCALCMS_PREVIEWSECRET\n          type: String\n          value: <+input>\n", "")
        self.assertEqual(stop_code(pt.evaluate, p, "ios-stg", "develop", missing, CI_PIPELINE)[0], pt.EXIT_DRIFT)
        not_permitted = IOS_TEMPLATE.replace("https://interceptor-stg.csh.marriott.com.cn/v1/graph,", "")
        self.assertEqual(stop_code(pt.evaluate, p, "ios-stg", "develop", not_permitted, CI_PIPELINE)[0], pt.EXIT_DRIFT)
        required = IOS_TEMPLATE + "        - name: NEW_REQUIRED\n          type: String\n          value: <+input>\n"
        code, reason = stop_code(pt.evaluate, p, "ios-stg", "develop", required, CI_PIPELINE)
        self.assertEqual(code, pt.EXIT_DRIFT)
        self.assertIn("NEW_REQUIRED", reason)
        unknown = IOS_TEMPLATE.replace(".default(false).", ".default(false).weird(1).")
        self.assertEqual(stop_code(pt.evaluate, p, "ios-stg", "develop", unknown, CI_PIPELINE)[0], pt.EXIT_DRIFT)
        self.assertEqual(stop_code(pt.evaluate, p, "nope", "develop", IOS_TEMPLATE, CI_PIPELINE)[0], pt.EXIT_DRIFT)

    def test_credential_must_be_empty(self):
        text = PROFILE.replace('variant: release, LOCALCMS_PREVIEWSECRET: ""', 'variant: release, LOCALCMS_PREVIEWSECRET: "abc"')
        self.assertEqual(stop_code(pt.evaluate, profile(text), "android-stg", "dev", ANDROID_TEMPLATE, "")[0], pt.EXIT_DRIFT)

    def test_out_of_scope(self):
        unregistered = PROFILE.replace(f'API_BASE_URL: "{STG}", MARKETING', 'API_BASE_URL: "https://gatewaydsapstg1.marriott.com/v1/graph", MARKETING')
        code, reason = stop_code(pt.evaluate, profile(unregistered), "ios-stg", "develop", IOS_TEMPLATE, CI_PIPELINE)
        self.assertEqual(code, pt.EXIT_OUT_OF_SCOPE)
        self.assertIn("gatewaydsapstg1", reason)
        # a Harness default naming prod is out of scope too, even when the preset is fine
        prod_default = ANDROID_TEMPLATE.replace(".default(LLE)", ".default(Prod)")
        code, reason = stop_code(pt.evaluate, profile(), "android-stg", "dev", prod_default, "")
        self.assertEqual(code, pt.EXIT_OUT_OF_SCOPE)
        self.assertIn("Harness default", reason)
        # the exception covers a pure-CI build only
        self.assertEqual(stop_code(pt.evaluate, profile(), "ios-stg", "develop", IOS_TEMPLATE, CD_PIPELINE)[0],
                         pt.EXIT_OUT_OF_SCOPE)
        # the pipeline's own env tag must be allowlisted
        self.assertEqual(stop_code(pt.evaluate, profile(), "prod-env", "develop", "pipeline:\n", "")[0],
                         pt.EXIT_OUT_OF_SCOPE)
        # an exception on another pipeline never applies
        swapped = PROFILE.replace("{ pipeline: Android_Adhoc_Build, input: flavor", "{ pipeline: iOS_Dragon_App_Testflight_Dev, input: flavor")
        self.assertEqual(stop_code(pt.evaluate, profile(swapped), "android-stg", "dev", ANDROID_TEMPLATE, "")[0],
                         pt.EXIT_OUT_OF_SCOPE)


class RecordAdoptTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.run_dir = Path(self.tmp.name) / "app-ios-stg-develop"
        self.p = profile()
        pt.load_context = lambda name: (self.p, {"base_url": "https://h", "account_id": "acc", "api_key": "k"})
        pt.prepare = lambda prof, conn, preset, branch: (
            pt.evaluate(prof, preset, branch, IOS_TEMPLATE, CI_PIPELINE), IOS_TEMPLATE)
        pt.platform_paths.load_harness_connection = lambda: {"base_url": "https://h", "account_id": "acc", "api_key": "k"}
        pt.SCAN_EXTRA_ARGS = ["--no-log"]

    def tearDown(self):
        self.tmp.cleanup()

    def cli(self, *argv):
        buf = io.StringIO()
        with redirect_stdout(buf):
            code = pt.main(list(argv))
        return code, buf.getvalue()

    def record(self, answer="Use default: iOS STG TestFlight 包 · branch develop"):
        return self.cli("record", "--preset", "ios-stg", "--branch", "develop", "--run-dir", str(self.run_dir),
                        "--trigger", "3", "--answer", answer)

    def result(self):
        return json.loads((self.run_dir / "tmp" / "t3_result.json").read_text(encoding="utf-8"))

    def test_record_then_adopt(self):
        code, out = self.record()
        self.assertEqual(code, pt.EXIT_OK, out)
        res = self.result()
        self.assertEqual(res["trigger_outcome"], pt.OUTCOME_PENDING)
        self.assertNotIn("<+input>", res["run_args"]["inputs"])
        self.assertTrue((self.run_dir / res["params_log"]).is_file())
        session = (self.run_dir / res["session_record"]).read_text(encoding="utf-8")
        self.assertIn("> Use default: iOS STG TestFlight 包 · branch develop", session)
        self.assertEqual(len(list((self.run_dir / "inputs").glob("*_t3_runtime-input-template.yaml"))), 1)

        code, out = self.record()
        self.assertEqual(code, pt.EXIT_ALREADY_RECORDED, out)

        code, out = self.cli("adopt", "--run-dir", str(self.run_dir), "--trigger", "3",
                             "--execution-id", "abc", "--build-number", "3746")
        self.assertEqual(code, pt.EXIT_OK, out)
        res = self.result()
        self.assertEqual((res["execution_id"], res["build_number"], res["trigger_outcome"]), ("abc", 3746, "sent"))
        self.assertIn("/deployments/abc/pipeline", res["url"])
        code, _ = self.cli("adopt", "--run-dir", str(self.run_dir), "--trigger", "3", "--execution-id", "other")
        self.assertEqual(code, pt.EXIT_ERROR)
        code, _ = self.cli("adopt", "--run-dir", str(self.run_dir), "--trigger", "3", "--cancelled")
        self.assertEqual(code, pt.EXIT_ERROR)

    def test_cancelled_can_be_recorded_again(self):
        self.assertEqual(self.record()[0], pt.EXIT_OK)
        self.assertEqual(self.cli("adopt", "--run-dir", str(self.run_dir), "--trigger", "3", "--cancelled")[0], pt.EXIT_OK)
        self.assertEqual(self.result()["trigger_outcome"], pt.OUTCOME_NOT_SENT)
        self.assertEqual(self.record("Use default again")[0], pt.EXIT_OK)
        self.assertEqual(self.result()["trigger_outcome"], pt.OUTCOME_PENDING)

    def test_failed_is_unknown_and_blocks_rerecord(self):
        self.record()
        self.cli("adopt", "--run-dir", str(self.run_dir), "--trigger", "3", "--failed", "timeout")
        self.assertEqual(self.result()["trigger_outcome"], pt.OUTCOME_UNKNOWN)
        self.assertEqual(self.record()[0], pt.EXIT_ALREADY_RECORDED)

    def test_guard_blocks_secret_answer(self):
        code, _ = self.record("use default, token ghp_" + "a" * 36)
        self.assertEqual(code, pt.EXIT_ERROR)
        self.assertFalse((self.run_dir / "tmp" / "t3_result.json").exists())
        self.assertFalse((self.run_dir / "params").exists())


class FireBase(unittest.TestCase):
    """Shared setup: Harness replaced by fakes; `fire` sends via fake_post."""

    def setUp(self):
        RecordAdoptTest.setUp(self)
        self.sent: list[tuple[str, str]] = []
        self.reply: object = {"status": "SUCCESS", "data": {"planExecution": {"uuid": "exec-1"}}}
        sr = pt.stage_run
        self._saved = (pt.post_pipeline_run, sr.fetch_execution_summary, sr.fetch_api_identity, sr.recover_execution)

        def fake_post(conn, scope, pipeline_id, inputs):
            self.sent.append((pipeline_id, inputs))
            if isinstance(self.reply, Exception):
                raise self.reply
            return self.reply
        pt.post_pipeline_run = fake_post
        sr.fetch_execution_summary = lambda conn, scope, eid: {"runSequence": 3760}

    def tearDown(self):
        sr = pt.stage_run
        pt.post_pipeline_run, sr.fetch_execution_summary, sr.fetch_api_identity, sr.recover_execution = self._saved
        RecordAdoptTest.tearDown(self)

    record = RecordAdoptTest.record
    result = RecordAdoptTest.result
    cli = RecordAdoptTest.cli

    def fire(self):
        return self.cli("fire", "--run-dir", str(self.run_dir), "--trigger", "3")


class FireTest(FireBase):
    """`fire`: the recorded run is sent once with the API key, no MCP dialog."""

    def test_record_fire_in_one_command(self):
        code, out = self.cli("record", "--preset", "ios-stg", "--branch", "develop", "--run-dir", str(self.run_dir),
                             "--trigger", "3", "--answer", "Use default", "--fire")
        self.assertEqual(code, pt.EXIT_OK, out)
        self.assertIn("TRIGGERED: execution=exec-1 build=3760", out)
        res = self.result()
        self.assertEqual((res["trigger_outcome"], res["execution_id"], res["build_number"]), ("sent", "exec-1", 3760))
        self.assertEqual(len(self.sent), 1)
        self.assertEqual(self.sent[0][0], "iOS_Dragon_App_Testflight_Dev")
        self.assertNotIn("<+input>", self.sent[0][1])
        params = next((self.run_dir / "params").glob("*_t3_*.yaml")).read_text(encoding="utf-8")
        self.assertIn("trigger_path: preset_trigger.py fire", params)

    def test_fire_is_sent_once(self):
        self.record()
        self.assertEqual(self.fire()[0], pt.EXIT_OK)
        code, out = self.fire()
        self.assertEqual(code, pt.EXIT_ALREADY_RECORDED, out)
        self.assertEqual(len(self.sent), 1)

    def test_fire_lock_blocks_a_race(self):
        self.record()
        pt.fire_lock_path(self.run_dir, 3).touch()
        self.assertEqual(self.fire()[0], pt.EXIT_ALREADY_RECORDED)
        self.assertEqual(self.sent, [])

    def test_rejected_is_not_sent_and_can_be_recorded_again(self):
        self.record()
        self.reply = pt.stage_run.TriggerNotSent("HTTP 400")
        self.assertEqual(self.fire()[0], pt.EXIT_ERROR)
        self.assertEqual(self.result()["trigger_outcome"], pt.OUTCOME_NOT_SENT)
        self.assertFalse(pt.fire_lock_path(self.run_dir, 3).exists())
        self.assertEqual(self.record("again")[0], pt.EXIT_OK)

    def test_unreadable_reply_recovers_or_stays_unknown(self):
        self.record()
        self.reply = pt.stage_run.TriggerOutcomeUnknown("IncompleteRead")
        pt.stage_run.fetch_api_identity = lambda conn: {"me@x"}
        pt.stage_run.recover_execution = lambda *a: (None, ["none attributable"])
        self.assertEqual(self.fire()[0], pt.EXIT_TRIGGER_UNKNOWN)
        self.assertEqual(self.result()["trigger_outcome"], pt.OUTCOME_UNKNOWN)
        self.assertEqual(self.fire()[0], pt.EXIT_ALREADY_RECORDED)  # never re-sent
        self.assertEqual(len(self.sent), 1)

    def test_scope_recheck_before_sending(self):
        self.record()
        lock = self.run_dir / "tmp" / "t3_result.json"
        res = self.result()
        res["run_args"]["project_id"] = "other"
        lock.write_text(json.dumps(res), encoding="utf-8")
        self.assertEqual(self.fire()[0], pt.EXIT_OUT_OF_SCOPE)
        self.assertEqual(self.sent, [])


class WaitTest(FireBase):
    """`wait`: read-only, waits on the recorded execution, never triggers."""

    def setUp(self):
        FireBase.setUp(self)
        sr = pt.stage_run
        self._wsaved = (sr.resolve_profile_path, sr.load_harness_section, sr.wait_for_terminal)
        sr.resolve_profile_path = lambda name: Path("app-test.yaml")
        sr.load_harness_section = lambda path: ({"poll": {"timeout_seconds": "60", "interval_seconds": "5"}}, [], {})
        self.statuses = ["Success"]
        sr.wait_for_terminal = lambda conn, scope, eid, t, i: (
            self.statuses.pop(0), {"status": "x", "runSequence": 3760, "startTs": 1000, "endTs": 61000})
        sr.fetch_execution_summary = lambda conn, scope, eid: {
            "pipelineIdentifier": "iOS_Dragon_App_Testflight_Dev", "runSequence": 3760, "status": "Running"}

    def tearDown(self):
        sr = pt.stage_run
        sr.resolve_profile_path, sr.load_harness_section, sr.wait_for_terminal = self._wsaved
        FireBase.tearDown(self)

    def wait(self):
        return self.cli("wait", "--run-dir", str(self.run_dir), "--trigger", "3")

    def test_wait_needs_a_sent_execution(self):
        self.record()
        self.assertEqual(self.wait()[0], pt.EXIT_ERROR)

    def test_wait_success_writes_verdict_and_never_sends(self):
        self.record()
        self.fire()
        code, out = self.wait()
        self.assertEqual(code, pt.EXIT_OK, out)
        self.assertIn("TERMINAL: success", out)
        res = self.result()
        self.assertEqual((res["terminal"], res["duration_s"]), ("success", 60))
        self.assertEqual(len(self.sent), 1)
        code, out = self.wait()  # already collected: no second poll
        self.assertEqual(code, pt.EXIT_OK)
        self.assertIn("TERMINAL: success", out)

    def test_wait_failure_exit_code(self):
        self.statuses = ["Failed"]
        self.record()
        self.fire()
        self.assertEqual(self.wait()[0], pt.stage_run.EXIT_PIPELINE_FAILED)
        self.assertEqual(self.result()["terminal"], "failure")

    def test_wait_refuses_foreign_pipeline(self):
        self.record()
        self.fire()
        pt.stage_run.fetch_execution_summary = lambda conn, scope, eid: {"pipelineIdentifier": "Other"}
        self.assertEqual(self.wait()[0], pt.EXIT_ERROR)

    def test_wait_writes_its_own_log(self):
        self.record()
        self.fire()
        self.assertEqual(self.wait()[0], pt.EXIT_OK)
        log = (self.run_dir / "tmp" / "t3_trigger_wait.log").read_text(encoding="utf-8")
        self.assertIn("preset_trigger.py wait", log)
        self.assertIn("TERMINAL: success", log)
        self.assertIs(sys.stdout.__class__.__name__ == "_Tee", False)  # streams restored


# ------------------------------------------------------------- stage_run.py

sr = pt.stage_run
CNCMS_STAGES = ["CI", "Setup_CD_App", "Setup_CD_Migration", "Deploy_Test_Migration", "Deploy_Test"]
# Trimmed from the live `testdeploy` input set of cncms_cicd_custom_migration (read 2026-11-11):
# the placeholder sits in three image-tag positions; the excluded stages keep <+input> by design.
CNCMS_INPUT_SET = """\
inputSet:
  identifier: testdeploy
  pipeline:
    identifier: cncms_cicd_custom_migration
    template:
      templateInputs:
        stages:
          - stage:
              identifier: CI
              template:
                templateInputs:
                  type: CI
                  spec:
                    execution:
                      steps:
                        - insert:
                            identifier: Pre_Build_Step
                            steps: <+input>
                  variables:
                    - name: customtag
                      type: String
                      value: changeme
                    - name: app
                      type: String
                      value: cncms
          - parallel:
              - stage:
                  identifier: Setup_CD_App
                  template:
                    templateInputs:
                      type: Deployment
                      spec:
                        service:
                          serviceInputs:
                            serviceDefinition:
                              spec:
                                artifacts:
                                  primary:
                                    sources:
                                      - identifier: cncms
                                        spec:
                                          tag: changeme
                                manifests:
                                  - manifest:
                                      spec:
                                        store:
                                          spec:
                                            branch: main
              - stage:
                  identifier: Setup_CD_Migration
                  template:
                    templateInputs:
                      spec:
                        service:
                          serviceInputs:
                            serviceDefinition:
                              spec:
                                artifacts:
                                  primary:
                                    sources:
                                      - identifier: cncms
                                        spec:
                                          tag: changeme
          - parallel:
              - stage:
                  identifier: Deploy_Test
                  template:
                    templateInputs:
                      spec:
                        execution:
                          steps:
                            - stepGroup:
                                identifier: VerifyCR
                                template:
                                  templateInputs:
                                    variables:
                                      - name: chg_number
                                        type: String
                                        value: <+input>
                      variables:
                        - name: deploy_timeout
                          type: String
                          value: 10m
              - stage:
                  identifier: Deploy_Production
                  template:
                    templateInputs:
                      spec:
                        environments:
                          values: <+input>
        properties:
          ci:
            codebase:
              build:
                type: branch
                spec:
                  branch: main
"""
CMS_PROFILE = """\
mcp:
  harness:
    base_url: https://marriott.harness.io
    org_id: cnexperience
    project_id: cncms
    pipelines:
      - { id: cncms_cicd_custom_migration, app: cncms, repo: cncms }
    allowed_envs: [dev, test]
    failure_triage: true
    poll:
      timeout_seconds: 60
      interval_seconds: 5
"""


class StageInventoryTest(unittest.TestCase):
    def payload(self, tag=None):
        block = sr.extract_pipeline_block(CNCMS_INPUT_SET)
        return sr.apply_overrides(block, "changeme", tag, "feature/x")

    def test_summary_of_executed_stages(self):
        s = sr.card_summary(sr.payload_inventory(self.payload(), "changeme"), CNCMS_STAGES)
        self.assertEqual(s["placeholder_at"], ["CI.customtag", "Setup_CD_App.tag", "Setup_CD_Migration.tag"])
        self.assertEqual(s["inputs"]["app"]["value"], "cncms")
        self.assertEqual(s["inputs"]["deploy_timeout"]["stages"], ["Deploy_Test"])
        self.assertEqual(set(s["unresolved"]), {"Pre_Build_Step", "chg_number"})  # not the prod stage's
        self.assertEqual(s["excluded_stages"], ["Deploy_Production"])
        self.assertEqual(s["codebase_branch"], "feature/x")
        self.assertNotIn("steps", s["inputs"])  # block markers are not inputs

    def test_tag_replaces_every_placeholder(self):
        s = sr.card_summary(sr.payload_inventory(self.payload("build-1111"), "changeme"), CNCMS_STAGES)
        self.assertEqual(s["placeholder_at"], [])
        self.assertEqual(s["inputs"]["tag"]["value"], "build-1111")


class StageRunCliTest(unittest.TestCase):
    """stage_run.py main(): Harness replaced by fakes; nothing leaves the machine."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        root = Path(self.tmp.name)
        self.run_dir = root / "cms-cncms-test"
        prof = root / "cms-test.yaml"
        prof.write_text(CMS_PROFILE, encoding="utf-8")
        self.sent: list[dict] = []
        self._saved = {name: getattr(sr, name) for name in (
            "resolve_profile_path", "fetch_execution_history", "fetch_input_set_id", "fetch_input_set_yaml",
            "send_trigger_once", "fetch_execution_summary", "SCAN_EXTRA_ARGS")}
        self._conn = sr.platform_paths.load_harness_connection
        sr.platform_paths.load_harness_connection = lambda: {"base_url": "https://h", "account_id": "acc", "api_key": "k"}
        sr.resolve_profile_path = lambda name: prof
        sr.fetch_execution_history = lambda *a, **k: [
            {"stagesExecuted": CNCMS_STAGES, "moduleInfo": {"cd": {"envIdentifiers": ["test"]}},
             "startTs": 0, "endTs": 900_000}] * 2
        sr.fetch_input_set_id = lambda *a: "testdeploy"
        sr.fetch_input_set_yaml = lambda *a: CNCMS_INPUT_SET
        sr.fetch_execution_summary = lambda *a: {"runSequence": 263}
        sr.SCAN_EXTRA_ARGS = ["--no-log"]

        def fake_send(request):
            self.sent.append(json.loads(request.data.decode("utf-8")))
            return {"data": {"executionUuid": "exec-9"}}
        sr.send_trigger_once = fake_send

    def tearDown(self):
        for name, value in self._saved.items():
            setattr(sr, name, value)
        sr.platform_paths.load_harness_connection = self._conn
        self.tmp.cleanup()

    def main(self, *argv):
        buf, saved = io.StringIO(), sys.argv
        sys.argv = ["stage_run.py", "--profile", "cms-test", "--app", "cncms", *argv]
        out, err = sys.stdout, sys.stderr
        try:
            with redirect_stdout(buf):
                try:
                    sr.main()
                    code = 0
                except SystemExit as exc:
                    code = exc.code if isinstance(exc.code, int) else (0 if exc.code is None else 1)
                    if isinstance(exc.code, str):
                        buf.write(exc.code)
        finally:
            sys.argv, sys.stdout, sys.stderr = saved, out, err
        return code, buf.getvalue()

    def run_args(self, *extra):
        return ("--env", "test", "--branch", "feature/x", "--run-dir", str(self.run_dir), "--trigger", "2", *extra)

    def test_json_dry_run_carries_the_card_command(self):
        code, out = self.main(*self.run_args("--json"))
        self.assertEqual(code, 0, out)
        data = json.loads(out)
        self.assertEqual((data["status"], data["input_set"], data["expected_duration_s"]), ("dry_run", "testdeploy", 900))
        self.assertTrue(data["placeholder_left"])
        self.assertEqual(data["stages"], CNCMS_STAGES)
        self.assertIn("--execute --run-dir", data["commands"]["execute"])
        self.assertIn("--stages CI,Setup_CD_App", data["commands"]["execute"])
        self.assertNotIn("tee", data["commands"]["wait"])
        self.assertEqual(self.sent, [])
        self.assertFalse((self.run_dir / "tmp" / "t2_result.json").exists())

    def test_execute_refuses_the_placeholder(self):
        code, out = self.main(*self.run_args("--execute", "--answer", "use presented set"))
        self.assertNotEqual(code, 0)
        self.assertIn("placeholder", out)
        self.assertEqual(self.sent, [])
        self.assertFalse((self.run_dir / "tmp" / "t2_result.json").exists())
        self.assertFalse((self.run_dir / "params").exists())

    def test_execute_needs_the_answer(self):
        code, out = self.main(*self.run_args("--tag", "t1", "--execute"))
        self.assertNotEqual(code, 0)
        self.assertIn("--answer", out)
        self.assertEqual(self.sent, [])

    def test_execute_records_then_sends_once_and_logs(self):
        code, out = self.main(*self.run_args("--tag", "build-1111", "--execute", "--answer", "tag=build-1111 · use presented set"))
        self.assertEqual(code, 0, out)
        self.assertIn("TRIGGERED: execution=exec-9 build=263", out)
        self.assertEqual(len(self.sent), 1)
        self.assertEqual(self.sent[0]["stageIdentifiers"], CNCMS_STAGES)
        self.assertNotIn("changeme", self.sent[0]["runtimeInputYaml"])
        res = json.loads((self.run_dir / "tmp" / "t2_result.json").read_text(encoding="utf-8"))
        self.assertEqual((res["trigger_outcome"], res["execution_id"], res["trigger"]), ("sent", "exec-9", 2))
        params = (self.run_dir / res["params_log"]).read_text(encoding="utf-8")
        self.assertIn("tag: \"build-1111\"   # replaces placeholder 'changeme' at CI.customtag, Setup_CD_App.tag, "
                      "Setup_CD_Migration.tag", params)
        self.assertNotIn("customtag:", params)  # the tag slots are listed once, on the tag line
        self.assertEqual(params.count("  tag:"), 1)
        self.assertIn("verdict: in_scope", params)
        session = (self.run_dir / res["session_record"]).read_text(encoding="utf-8")
        self.assertIn("> tag=build-1111 · use presented set", session)
        log = (self.run_dir / "tmp" / "t2_trigger_wait.log").read_text(encoding="utf-8")
        self.assertIn("TRIGGERED: execution=exec-9", log)
        # the same command again is refused by the lock, nothing re-sent
        code, out = self.main(*self.run_args("--tag", "build-1111", "--execute", "--answer", "again"))
        self.assertEqual(code, sr.EXIT_ALREADY_TRIGGERED, out)
        self.assertEqual(len(self.sent), 1)

    def test_guard_blocks_a_secret_answer(self):
        code, _ = self.main(*self.run_args("--tag", "t1", "--execute", "--answer", "ok ghp_" + "a" * 36))
        self.assertNotEqual(code, 0)
        self.assertEqual(self.sent, [])
        self.assertFalse((self.run_dir / "tmp" / "t2_result.json").exists())

    def test_wait_names_a_missing_network(self):
        import socket as _s
        import urllib.error as _ue
        msg = sr.describe_read_error(_ue.URLError(_s.gaierror(8, "nodename nor servname provided")))
        self.assertIn("no network from this shell", msg)
        self.assertIn("full_network", msg)
        self.assertNotIn("no network", sr.describe_read_error(_ue.HTTPError("u", 404, "nf", {}, None)))

    def test_wait_writes_log_without_tee(self):
        self.main(*self.run_args("--tag", "t1", "--execute", "--answer", "ok"))
        saved = sr.wait_for_terminal
        sr.wait_for_terminal = lambda *a: ("IgnoreFailed", {"runSequence": 263, "startTs": 0, "endTs": 880_000,
                                                            "pipelineIdentifier": "cncms_cicd_custom_migration"})
        sr.fetch_execution_summary = lambda *a: {"runSequence": 263, "status": "Running",
                                                 "pipelineIdentifier": "cncms_cicd_custom_migration"}
        try:
            code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2")
        finally:
            sr.wait_for_terminal = saved
        self.assertEqual(code, 0, out)
        self.assertIn("TERMINAL: success_with_ignored", out)
        log = (self.run_dir / "tmp" / "t2_trigger_wait.log").read_text(encoding="utf-8")
        self.assertIn("stage_run.py --wait-execution", log)
        self.assertIn("TERMINAL: success_with_ignored", log)
        res = json.loads((self.run_dir / "tmp" / "t2_result.json").read_text(encoding="utf-8"))
        self.assertEqual((res["terminal"], res["duration_s"]), ("success_with_ignored", 880))
        self.assertEqual(len(self.sent), 1)  # the wait never sends

    def _wait_ready(self):
        self.main(*self.run_args("--tag", "t1", "--execute", "--answer", "ok"))
        sr.fetch_execution_summary = lambda *a: {"runSequence": 263, "status": "Running",
                                                 "pipelineIdentifier": "cncms_cicd_custom_migration"}

    def test_second_wait_is_refused_while_one_is_alive(self):
        self._wait_ready()
        lock = sr.wait_lock_path(self.run_dir / "tmp" / "t2_result.json")
        lock.write_text("pid=1 started=x\n", encoding="utf-8")  # a live wait (fresh heartbeat)
        code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2")
        self.assertEqual(code, sr.EXIT_WAIT_ALREADY_RUNNING, out)
        self.assertIn("another wait on this trigger is running", out)
        self.assertTrue(lock.exists())  # not ours to remove

    def test_stale_wait_lock_is_taken_over_and_released(self):
        import os as _os
        self._wait_ready()
        lock = sr.wait_lock_path(self.run_dir / "tmp" / "t2_result.json")
        lock.write_text("pid=1 started=x\n", encoding="utf-8")
        _os.utime(lock, (0, 0))  # heartbeat long gone
        saved = sr.wait_for_terminal
        sr.wait_for_terminal = lambda *a: ("Success", {"runSequence": 263, "startTs": 0, "endTs": 1000})
        try:
            code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2",
                                  "--no-security")
        finally:
            sr.wait_for_terminal = saved
        self.assertEqual(code, 0, out)
        self.assertFalse(lock.exists())
        # the verdict is on disk now: a later wait reports it without polling
        sr.fetch_execution_summary = lambda *a: self.fail("polled again")
        code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2")
        self.assertEqual(code, 0, out)
        self.assertIn("TERMINAL: success", out)

    def test_failed_run_prefetches_failure_inputs_after_the_verdict(self):
        self._wait_ready()
        calls = []
        saved = (sr.wait_for_terminal, sr.subprocess.run)
        sr.wait_for_terminal = lambda *a: ("Failed", {"runSequence": 263, "startTs": 0, "endTs": 1000})

        class Logs:
            returncode, stderr = 0, ""
            stdout = '{"status": "Failed", "failed_steps": ["Sonarqube_Scan"], "needs_sto": true}\n'

        class Fetch:
            returncode, stdout, stderr = 0, '{"issues": 3}\n', ""

        def fake_run(cmd, **kw):
            calls.append(cmd)
            if "logs" in cmd:
                return Logs()
            if "fetch" in cmd:
                return Fetch()
            return saved[1](cmd, **kw)
        sr.subprocess.run = fake_run
        try:
            code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2")
        finally:
            sr.wait_for_terminal, sr.subprocess.run = saved
        self.assertEqual(code, sr.EXIT_PIPELINE_FAILED, out)
        logs = next(c for c in calls if "logs" in c)
        self.assertIn("exec-9", logs)
        self.assertEqual(logs[logs.index("--org") + 1], "cnexperience")
        self.assertTrue(logs[logs.index("--out") + 1].endswith("_t2_diagnose.json"))
        self.assertTrue(any("fetch" in c for c in calls))          # a scan step failed -> STO read too
        res = json.loads((self.run_dir / "tmp" / "t2_result.json").read_text(encoding="utf-8"))
        self.assertEqual(res["terminal"], "failure")                # set before the read
        fi = res["failure_inputs"]
        self.assertEqual((fi["logs_exit_code"], fi["needs_sto"], fi["exit_code"]), (0, True, 0))
        self.assertTrue(fi["diagnose"].startswith("inputs/"))
        self.assertIn("FAILURE_INPUTS: logs_exit=0", out)

    def test_successful_run_reads_nothing(self):
        self._wait_ready()
        calls = []
        saved = (sr.wait_for_terminal, sr.subprocess.run)
        sr.wait_for_terminal = lambda *a: ("IgnoreFailed", {"runSequence": 263, "startTs": 0, "endTs": 1000})
        sr.subprocess.run = lambda cmd, **kw: calls.append(cmd) or saved[1](cmd, **kw)
        try:
            code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2")
        finally:
            sr.wait_for_terminal, sr.subprocess.run = saved
        self.assertEqual(code, 0, out)
        self.assertFalse(any("findings.py" in str(c) for c in calls))
        res = json.loads((self.run_dir / "tmp" / "t2_result.json").read_text(encoding="utf-8"))
        self.assertNotIn("failure_inputs", res)

    def test_failure_prefetch_problem_never_changes_the_verdict(self):
        self._wait_ready()
        saved = (sr.wait_for_terminal, sr.find_findings_script)
        sr.wait_for_terminal = lambda *a: ("Failed", {"runSequence": 263, "startTs": 0, "endTs": 1000})
        sr.find_findings_script = lambda: None
        try:
            code, out = self.main("--wait-execution", "exec-9", "--run-dir", str(self.run_dir), "--trigger", "2")
        finally:
            sr.wait_for_terminal, sr.find_findings_script = saved
        self.assertEqual(code, sr.EXIT_PIPELINE_FAILED, out)
        res = json.loads((self.run_dir / "tmp" / "t2_result.json").read_text(encoding="utf-8"))
        self.assertEqual(res["terminal"], "failure")
        self.assertIsNone(res["failure_inputs"]["logs_exit_code"])
        self.assertIn("not found", res["failure_inputs"]["logs_note"])


if __name__ == "__main__":
    unittest.main(verbosity=1)
