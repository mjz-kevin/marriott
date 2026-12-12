# Verify report · CMS-GCD-302 · attempt 3

**Head verified**: `44a4a2bcd6735dd62996b0d2199c008fdd2248d0` + staged test / test-infra changes (formatted by the repo's prettier pre-commit equivalent), committed right after this report on `feat-ai/GCD-302-Mby-Audio`
**Diff base**: merge-base `926bd124caf258b65ebfd679400db92c39d99800`
**Verdict**: **pass**

## ① Build — pass
`nx run-many -t lint build typecheck -p mby-app @marriott/mby-components @marriott/campaigns-common --skipNxCache` → success (`tmp/build-a3b.log`).

## ② Contract — skipped (no tech solution)

## ③ Unit tests — pass
- Pass rate: mby-app 159/159 · mby-components 107/107 · campaigns-common 17/17 (new test target) = 283/283
- Line coverage: min_line=0 (report only)
- **Diff coverage**: lines 871/871 = 100% · branches 691/691 = 100% · DEV-approved untested 3 (excluded)
  - before (a1 re-verify, 2 projects): lines 450/836 = 53.8% · branches 349/682 = 51.2%
  - campaigns-common now measured (+35 lines, +12 branches incl. index.ts re-exports)
- DEV-approved untested (Q1 「不修改」, sessions/20261130-104706_dev-answers-a2.md):
  - libs/campaigns/mby-components/src/mby/audio/useMbyAudioPlayback.ts:81 (branch)
  - libs/campaigns/mby-components/src/mby/audio/useMbyAudioPlayback.ts:137 (branch)
  - libs/campaigns/mby-components/src/organisms/MbyHeroCarousel/Component.tsx:49 (branch)
- Forbidden markers: none
- No executable code: mby/model/types.ts, services/index.ts
- Reports: `tmp/cov/a3-final/{mby-app,mby-components,campaigns-common}/lcov.info`, `tmp/cov/a3-final/diffcov.md`

## ④ Acceptance — pass
No production code changed since a1 (only `*.spec.*`, `__tests__/`, `libs/campaigns/common/{jest.config.cts,tsconfig.spec.json,tsconfig.json exclude}`). T1–T4 pass. sensitive-data-guard on the test diff: CLEAN (`tmp/a3-test-diff.patch`).

## Test infra added (Q2)
- `libs/campaigns/common/jest.config.cts`, `tsconfig.spec.json` (mirrors mby-components); `tsconfig.json` excludes spec files from the lib build. Nx `@nx/jest/plugin` infers the `test` target; no package.json / lockfile change.
