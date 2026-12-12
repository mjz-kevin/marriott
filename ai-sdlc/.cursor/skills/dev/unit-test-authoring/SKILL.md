---
name: unit-test-authoring
description: >-
  Based on the Story-level detailed tech solution (or the Story's acceptance criteria when there is none),
  generate the unit-test code for every task and for every production file the Story's diff adds or
  changes, covering happy path / negative / boundary and failure fallback until every executable line
  and branch of those files is covered, using the test framework declared in the team profile, with
  test data mandatorily synthetic / mock. Also closes the uncovered `file:line` gaps that
  unit-test-runner reports. Use when the development step needs to fill in unit tests after
  implementing code, when the solution requires writing unit tests, or when diff coverage has gaps;
  triggers: unit test / write unit tests / 写单测 / 生成单元测试 / 补单测 / 单元测试用例 / 补覆盖率.
metadata:
  agent: Dev Agent
---

# unit-test-authoring — generating the unit tests the Story needs, until the diff is fully covered

Two baselines, each with its own job:

- **What behavior to assert** comes from the detailed tech solution's tasks / interfaces, or the Story's (clarified) acceptance criteria when there is no solution. Don't invent behavior they don't call for.
- **Which code must be covered** comes from the Story's diff: every production file it adds or changes — including files no task names (glue, helpers, routes, adapters) — must have all its executable lines and branches covered. Target 100%, measured exactly as `unit-test-runner` S1b / S3b (file-level scope).

Cover the four categories happy path, negative, boundary, and failure fallback for each unit.

| Dimension | Description |
|------|------|
| Purpose | Generate unit-test code for every task / interface (happy path / negative / boundary / failure fallback) and for every changed production file, until the diff has no uncovered line / branch |
| Input | The task baseline (detailed tech solution, or the Story's clarified ACs) + the implementation code under test + the diff base SHA + the team test config; in gap mode, the uncovered `file:line` list from `unit-test-runner` |
| Output | Syntactically correct, framework-conforming unit-test code on the Feature branch, with synthetic / mock data, plus a coverage self-check result |
| Scope | Only writes unit tests; doesn't change the business code under test. May run the `unit-test-runner` S1 + S1b command (one run, in the normal sandbox) as a self-check; the verdict stays with the verification step |

## 0. Config values

`{profile}` is the current profile file name (without extension, e.g. `app-prod` / `cms-test`), resolved and passed in by the caller via the profile-selection step (`profile.py resolve` gives its absolute path); if it is not passed in or the file does not exist → stop, don't guess.

| Purpose | Config key |
|------|----|
| Language stack | `profiles/{profile}.yaml` → `code.languages` |
| Test framework | `profiles/{profile}.yaml` → `test.unit.*.framework` — selected by the end / repo where the code under test lives |
| Unit-test placement | iOS (`test_style: spm_module_scheme`): write into the directory for the module under test's `modules.*.test_target` (`{package_dir}/Tests/{test_target}/`), **not the main shell `DragonAppTests`**; other ends follow the repo's existing unit-test directory convention |
| Coverage spec | `profiles/{profile}.yaml` → `test.coverage` (`enabled` turns on the diff-coverage target; `min_line` is the whole-package hint) |

Required config keys missing (TBD) → stop and ask for them; don't guess the test framework.

## 1. Prerequisites

| # | Condition |
|---|------|
| 1 | The task baseline is available: the detailed tech solution's task list / interfaces, or the Story's clarified acceptance criteria when there is no solution |
| 2 | The implementation code under test is already on the Feature branch (for a task with no implementation, generate only a to-be-implemented stub test and note it) |
| 3 | The unique test framework can be resolved per end / repo |
| 4 | The repo's local working directory is provided by the caller at runtime (unit-test files are written into it) |

## 2. Workflow

```
- S1 Build the test scope: tasks / interfaces from the baseline + every changed production file of the diff
- S2 Design four categories of cases for each: happy path / negative / boundary / failure fallback
- S3 Generate unit-test code in the team framework (synthetic / mock data)
- S4 Self-check: every task / interface has a test, and the diff has no uncovered line / branch
- S5 Report the scope list, the self-check result, and any remaining gap with its reason
```

**Gap mode** — when invoked with the uncovered `file:line` list from `unit-test-runner` (a `fail — diff coverage` verdict), skip S1–S2 for everything else and work only on that list: open each `file:line`, find the condition that leads to it (`if` / `else` / `switch` case / `??` / `?.` / ternary / `&&` render / `catch` / `guard` / early return / default parameter), and add one asserted case that drives execution through it. Then S4.

### S1 Build the test scope

1. **Tasks / interfaces**: every item of the solution's task list and every interface in its interface definitions (or every clarified AC when there is no solution) gets a unit test. This catches a branch the baseline requires but the implementation omitted.
2. **Changed production files**: `git diff --name-only --diff-filter=AMR {base_sha}..HEAD` with `{base_sha}` = `git merge-base {baseline_sha} HEAD`, filtered as in `unit-test-runner` S1b. Every file with executable logic is in scope even if no task names it. Files with no executable code (type-only, pure re-export) need no test.

### S2 Four-category case design

Each unit under test covers at least the following four categories (for a category with no corresponding scenario, write a comment stating "not applicable for this item," don't leave it blank):

| Category | Covered content |
|------|------|
| Happy path | The expected output and state under valid input |
| Negative | The error or rejection under illegal / unauthorized / wrong-type input |
| Boundary | Boundary conditions such as null, zero, max/min, overlength, concurrency edges |
| Failure fallback | The fallback behavior the solution specifies when a dependency (interface / storage) fails (fallback value / degradation / no silent failure) |

Failure-fallback cases must align item by item with the "null / failure fallback" in the detailed solution's interface definitions.

How to reach the code, by shape (any stack):

| Code shape | How to test it |
|------|------|
| Pure function / mapper / adapter | Table-driven cases; for every optional field: present, empty, missing |
| IO boundary (HTTP, DB, storage, system API, SDK) | Mock at the boundary; success, error response, thrown error / timeout |
| UI component | Every render branch (empty / loading / error / data, each conditional block) plus each interaction callback |
| Hook / ViewModel / state holder | Drive it through its public API; assert state after each action, including error and reset |
| Async, timers, events, media | Fake timers / test scheduler / fake media element; completion, failure, cancellation, out-of-order |
| Config / env / feature flag | One case per value that changes behavior, including unset |
| Error handling | At least one case per `catch` / fallback / default branch |
| Route / page / entry glue (Next route handler, server component, Activity, SwiftUI App) | Call it directly with a constructed request / props and mocked framework APIs; if the logic can't be reached without a code change, report the lines as a testability gap (S4), don't skip them silently |

Framework notes: Jest / Vitest — `@testing-library/react` (`render`, `renderHook`, `act`), `jest.mock` / `vi.mock` at module boundaries, `jest.useFakeTimers()`; a Next route handler is called with `new Request(url, init)`, a server component with `await Page(props)` then rendered. JUnit — see the Android base-class mapping below. XCTest — inject protocols / closures for dependencies, `XCTestExpectation` for async.

### S3 Generate unit-test code

Generate per the framework declared in `test.unit.*.framework` (e.g. APP: XCTest / JUnit; CMS: cncms = vitest, monorepo = jest). Keep the style consistent with the repo's existing unit tests under test; assertions are explicit, don't write empty tests that run without asserting. After generating, do a **static self-check** (syntax correct, imports/symbols resolvable, conforming to framework conventions).

**Android (gradle / JUnit) test base-class mapping** (a Dragon App-specific convention; pick the test base class by the class-under-test's parent, don't invent a new base class):

| Type under test | Test base class |
|------|------|
| Extends `MarriottBaseLegacyViewModel` (View UI) | `MarriottBaseViewModelTest` |
| Extends `MarriottBaseComposeViewModel` (Compose UI) | `MarriottBaseComposeViewModelTest` |
| Extends `MarriottNestedViewModel` (View UI) | `MarriottNestedViewModelTest` |
| Extends `MarriottComposeNestedViewModel` (Compose UI) | `MarriottComposeNestedViewModelTest` |
| Extends `MarriottStateGenericItem` | `MarriottStateGenericItemTest` |
| A Builder class (constructs a domain model, e.g. `GQLPropertyInfoBuilder` / `BookingModelBuilder`) | `MarriottBaseBuilderTest` |
| A Repository / Util / other non-VM non-Builder class (e.g. `ValidationUtils` / `DateUtils` / `BookingRepository`) | `MarriottBaseTest` |

Android style conventions: the test file name = the source file name with `Test` appended, the directory mirrors the source structure; test method names wrapped in backticks, following given-when-then; mock dependencies with `relaxed = true`; prefer custom assertions (`isTrue()` / `isEqualTo()`, etc.); imports sorted with no unused imports.

### S4 Self-check

1. **Scope**: every task / interface from S1 has at least one test file / case covering it.
2. **Diff coverage** (when `test.coverage.enabled: true`): run the **same single command** as `unit-test-runner` S1 + S1b (not just the test files written here: lines other tests already cover would show as gaps), in the normal sandbox, and read it with the S3b rules. Uncovered line / branch left → back to S2–S3 for exactly those `file:line`; repeat at most 3 rounds. Record the HEAD SHA and `git status --short` with the last report: if they are unchanged when verification starts, `unit-test-runner` may reuse this run instead of running the suite again.
3. Still uncovered after that → list each `file:line` with the reason it can't be reached (e.g. logic inline in an entry file, an unmockable dependency, a missing test target) and the smallest code change that would make it testable. This is a **testability gap**: the caller takes it to the DEV; this step never changes business code and never marks the line as covered.

This self-check reduces verify<->fix loops; the pass / fail verdict stays with `unit-test-runner`.

## 3. Mandatory rules

| Rule | Description |
|------|------|
| Scope follows baseline + diff | Behavior comes from the solution's tasks / interfaces (or the Story's clarified ACs); coverage scope is every changed production file of the diff |
| All four categories covered | Happy path / negative / boundary / failure fallback; for a not-applicable category write an explanatory comment, don't silently omit it |
| Synthetic / mock data | Test data is mandatorily synthetic / mock; real secrets, internal domains, real member IDs, and real phone numbers are forbidden |
| Don't change business code | Only write tests; when the implementation doesn't match the solution, or a line can't be tested without a code change, record it as a finding and hand it downstream |
| Self-check reuses the runner command | The self-check is the `unit-test-runner` S1 + S1b command, run once per round in the normal sandbox; no per-file runs, no ad-hoc scripts, no elevated permission unless the run fails with a permission error; the verdict is the verification step's job |
| Assertions can't be empty | Every test has an explicit assertion on an observable result; calling without asserting is forbidden |
| Real coverage only | No snapshot-only tests; never mock the unit under test itself; never add a coverage-suppression marker (`istanbul ignore`, `c8 ignore`, `v8 ignore`, `@Generated`, `coverage:ignore`) or change a coverage threshold / exclusion |
| Don't hardcode | The test framework comes from the team config; don't hardcode |

## 4. Quality gates

- Every task / interface in the baseline has a corresponding unit test (the scope list is complete)
- Every changed production file with executable logic has tests, and the self-check leaves no uncovered line / branch, or each remaining one is reported as a testability gap with its reason
- Each item covers happy path / negative / boundary / failure fallback, with an explanatory comment for not-applicable ones
- Failure-fallback cases align item by item with the solution interfaces' "null / failure fallback"
- The test code is syntactically correct, conforms to framework conventions, has explicit assertions, and matches the style of the repo's existing unit tests
- No real secrets / internal domains / real member IDs / real phone numbers
- Uses the test framework declared in the team config (not guessed)

## 5. Output

```markdown
Unit tests generated: {repo} / {framework}

| Task / interface / file | Test file | Happy path | Negative | Boundary | Failure fallback |
|------|------|:--:|:--:|:--:|:--:|
| {item} | {file} | ✓ | ✓ | ✓ | ✓ |

- **Self-check diff coverage**: lines {covered}/{total} · branches {covered}/{total} (rounds {n})
- **Testability gaps**: {file:line — reason — smallest code change that would make it testable / none}
- **Next step**: enter the verification step to run the unit tests and tally pass rate, coverage, and diff coverage
```

## 6. Troubleshooting

| Symptom | Handling |
|------|------|
| An item in the solution lacks a testable interface definition | Record it as a finding and report, generate a to-be-implemented stub test and note it, don't invent assertions |
| Can't resolve the test framework | Stop; state the missing config key and the owner to supply it |
| The implementation doesn't match the solution interface | Record it as a finding and hand downstream, don't change business code on your own |
| Test data looks like a real sensitive value | Stop, replace it with synthetic / mock before delivering |
| A changed line can't be reached by any test without changing code | Report it as a testability gap (file:line, reason, smallest fix); the caller asks the DEV to approve a testability refactor or to approve the line as untested |

## 7. Related

- Upstream: feature-branch (provides the Feature branch and the associated detailed tech solution + task list)
- Downstream: unit-test-runner (runs the unit tests and tallies pass rate, coverage, and diff coverage; its uncovered `file:line` list comes back here in gap mode)
