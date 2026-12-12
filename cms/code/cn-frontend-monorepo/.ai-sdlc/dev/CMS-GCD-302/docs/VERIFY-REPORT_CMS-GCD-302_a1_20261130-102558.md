# Verify report · CMS-GCD-302 · attempt 1 (re-verify under new diff-coverage rules)

**Head**: `44a4a2bcd6735dd62996b0d2199c008fdd2248d0` on `feat-ai/GCD-302-Mby-Audio`
**Diff base**: `git merge-base 9c3a0dac… HEAD` = `926bd124caf258b65ebfd679400db92c39d99800`
**Verdict**: fail — diff coverage (attempt 1 < retry_cap 3 → attempt 2, D4 gap mode, tests only)
**Supersedes**: the attempt-1 `pass` of 2026-11-27 (computed before unit-test-runner S1b/S3b existed)

## ① Build — pass
`nx run-many -t lint build typecheck -p mby-app @marriott/mby-components` → success. Log `tmp/build-a1-reverify.log`.

## ② Contract — skipped
No Story-level tech solution / interface definition.

## ③ Unit tests — fail (diff coverage)
- Pass rate: mby-components 28/28 (9 suites), mby-app 20/20 (8 suites)
- Line coverage: min_line=0 (report only)
- **Diff coverage**: lines 450/836 = 53.8% · branches 349/682 = 51.2% · DEV-approved untested 0
- Forbidden markers: none
- Reports: `tmp/cov/a1-reverify/{mby-app,mby-components}/lcov.info`, table `tmp/cov/a1-reverify/diffcov.md`
- No executable code (not counted): `mby/model/types.ts` (types only), `services/index.ts` (`export {}`)
- **uncovered — no test target** (DEV decision): `libs/campaigns/common/src/{SeamlessAuthApiClient.ts,logger.ts,index.ts}`

## ④ Acceptance — pass (behavior unchanged since a1)
T1–T4 pass per the 2026-11-27 report; no sensitive data in diff.

## Failed items
- unit_test / diff coverage: 28 files with uncovered lines/branches (see `tmp/cov/a1-reverify/diffcov.md`)
- unit_test / no test target: 3 files in `libs/campaigns/common`
