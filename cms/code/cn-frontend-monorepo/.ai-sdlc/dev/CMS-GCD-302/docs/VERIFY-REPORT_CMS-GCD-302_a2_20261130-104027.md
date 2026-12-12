# Verify report · CMS-GCD-302 · attempt 2

**Head**: `44a4a2bcd6735dd62996b0d2199c008fdd2248d0` + uncommitted test-only changes (21 spec files) on `feat-ai/GCD-302-Mby-Audio`
**Diff base**: merge-base `926bd124caf258b65ebfd679400db92c39d99800`
**Verdict**: fail — diff coverage (residual items are not test-fixable → DEV decision; not auto-looped) · commit additionally held by sensitive-data-guard

## ① Build — pass
`nx run-many -t lint build typecheck -p mby-app @marriott/mby-components --skipNxCache` → success. Log `tmp/build-a2.log`.

## ② Contract — skipped (no tech solution)

## ③ Unit tests — fail (diff coverage, residual)
- Pass rate: mby-app 159/159 (16 suites), mby-components 107/107 (10 suites)
- Line coverage: min_line=0 (report only)
- **Diff coverage**: lines 836/836 = 100.0% · branches 679/682 = 99.6% · DEV-approved untested 0
  (before: lines 450/836 = 53.8% · branches 349/682 = 51.2%)
- Forbidden markers: none
- Reports: `tmp/cov/a2-verify/{mby-app,mby-components}/lcov.info`, `tmp/cov/a2-verify/diffcov.md`

| File | Uncovered lines | Uncovered branches (line) | Reason |
|------|-----------------|---------------------------|--------|
| libs/campaigns/mby-components/src/mby/audio/useMbyAudioPlayback.ts | — | 81 | testability gap: `if (!audio) return` — first effect always sets `audioRef` before this effect |
| libs/campaigns/mby-components/src/mby/audio/useMbyAudioPlayback.ts | — | 137 | testability gap: `reload` `if (!audio) return` — `audioRef` set on mount, never cleared |
| libs/campaigns/mby-components/src/organisms/MbyHeroCarousel/Component.tsx | — | 49 | testability gap: `onSelect` `if (!emblaApi) return` — only invoked when `emblaApi` exists |
| libs/campaigns/common/src/SeamlessAuthApiClient.ts | uncovered — no test target | | `@marriott/campaigns-common` has no `test` target |
| libs/campaigns/common/src/logger.ts | uncovered — no test target | | same |

`libs/campaigns/common/src/index.ts` — re-exports only (no executable code). `mby/model/types.ts`, `services/index.ts` — no executable code.

## ④ Acceptance — pass
No production code changed since a1; T1–T4 still pass (new tests add assertions for each AC path). No sensitive data in production diff.

## sensitive-data-guard (pre-commit, test diff) — BLOCKED
7 hits, all synthetic test literals (type secret/high): `tmp/a2-test-diff.patch` L1828, L2377, L2411, L2421, L2516, L2517, L2624. Not self-redacted; commit held for DEV decision.

## Failed items
- unit_test / testability gap: useMbyAudioPlayback.ts:81, :137; MbyHeroCarousel/Component.tsx:49
- unit_test / no test target: libs/campaigns/common/src/SeamlessAuthApiClient.ts, logger.ts
- guard: 7 synthetic secret-shaped literals in new tests
