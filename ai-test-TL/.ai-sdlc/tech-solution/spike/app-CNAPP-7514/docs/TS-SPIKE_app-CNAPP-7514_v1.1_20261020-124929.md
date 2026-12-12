This document was created with AI assistance.

## Document Information

| Item | Content |
|------|---------|
| Product / Feature Name | [Android] Upgrade Embrace SDK to 9.x to adopt new Embrace Session functionality (CNAPP-7514) |
| Version | v1.1 |
| Author | — |
| Date | 2026-10-20 |
| Status | Under Review |

## Version Change Log

| Version | Update Date | Change Type | Description | Author | Reviewer |
|---------|-------------|-------------|-------------|--------|----------|
| v1.0 | 2026/10/20 | A | Initial version | — | — |
| v1.1 | 2026/10/20 | M | No build PoC this cycle; build checks moved to development | — | — |

**Type Description: A = Add | M = Modification | D = Deletion**

## 1. Background and Research Goals

- **Problem / uncertainty:** The Android app (`android-dragon-app`, branch `dev`) runs Embrace Android SDK 7.9.2. Adopting the 9.x user-session model requires crossing two major versions: 7.x → 8.x changes the build side (Gradle plugin rename, internal modularization, OkHttp / HttpURLConnection instrumentation split, JDK 17 minimum), and 8.x → 9.x renames all session APIs to `UserSession*` and changes property lifetime semantics (`PropertyScope`). It is unclear whether both jumps can ship together without a gap in production telemetry (crashes, sessions, network data) and with a clean rollback path.
- **Research goals:**
  1. Choose the upgrade path: one-step 7.9.2 → 9.3.1 versus two-step (ship 8.4.0 first, then 9.3.1).
  2. Confirm how the three existing session properties (`language`, Akamai BMP flag, EAA sign-in state, all set today with `permanent = false`) keep their dashboard coverage under `PropertyScope.USER_SESSION` with a `UserSessionListener` replay.
- **Decision criteria (TL, clarification round 2):** lowest risk to production telemetry continuity and to rollback comes first; total effort and number of releases are secondary.
- **Time box:** 3 working days (2026-10-20 – 2026-10-22).
- **Constraints:**
  - Target version 9.3.1 (latest on Maven Central; latest 8.x is 8.4.0).
  - Android only; Embrace calls are wrapped in `CrashReporter.kt`; downstream callers `AkamaiBMPInterceptor.kt:115` and `AuthManager.kt:555,558` must not change.
  - Keep OkHttp network instrumentation (add `io.embrace:embrace-android-instrumentation-okhttp`); accept the default lite HttpURLConnection instrumentation (no `embrace-android-instrumentation-huc`).
  - Toolchain already meets the 8.x minimums: JDK 17 (local Temurin 17.0.20.1, Java / JVM target 17), Kotlin 2.1.10 (SDK needs ≥ 2.0.21), AGP 8.9.3, Gradle 8.11.1, minSdk 29.
  - 10 product flavors each carry an `embrace-config.json` (oneDev1, oneTst, oneTst2, oneUat, oneUat2, oneStg, onePerf, onePerf2, oneProd, wiremock).
  - No build PoC this cycle (TL decision); only the static API check was done. Build verification moves to the development Story.

## 2. Evaluation Dimensions

| Dimension | Description |
|-----------|-------------|
| Implementation Complexity | Number of build / code changes per delivery and difficulty of isolating compile errors |
| Multi-Platform / Multi-Implementation Consistency | Consistency of telemetry across the 10 flavors and with the existing dashboard data definitions (iOS is out of scope for this ticket) |
| Performance | App start (SDK init on main thread), APK size delta, no regression in startup span / network capture |
| Maintainability / Extensibility | Removal of deprecated APIs (`Embrace.getInstance()`), alignment with the 9.x session model for future Embrace features |
| Dependencies and Risks | Telemetry continuity (crash / NDK / session / OkHttp data), mapping-file upload by the Gradle plugin, rollback granularity, release-train dependency |
| Reusability | Whether the `CrashReporter` session-property cache + listener replay can be reused for future properties |

## 3. Solution Comparison

### Option A: One-step upgrade to 9.3.1

- **Approach / architecture:** A single change set and a single release move the Gradle plugin, SDK, and session APIs from 7.9.2 directly to 9.3.1.

Figure 1: Option A delivery path (yellow = changed in this delivery)

```mermaid
flowchart LR
    subgraph REL1["Release N"]
        BLD["Build config: plugin io.embrace.gradle + embrace-gradle-plugin 9.3.1"]
        DEP["Dependencies: embrace-android-sdk 9.3.1 + instrumentation-okhttp"]
        API["CrashReporter: addUserSessionProperty + PropertyScope + UserSessionListener replay"]
        TST["Unit tests: CrashReporterTest / AuthManagerTest"]
    end
    V7["Production on 7.9.2"] --> BLD --> DEP --> API --> TST --> DASH["Embrace Dashboard verification"]
    DASH -.->|"telemetry gap found"| RB["Roll back whole release to 7.9.2"]
    classDef changed fill:#fff3cd,stroke:#b8860b
    class BLD,DEP,API,TST changed
```

- **Key implementation points:**
  1. `gradle/libs.versions.toml`: `embrace = "9.3.1"`; replace `embrace-swazzler` with artifact `io.embrace:embrace-gradle-plugin`; add `io.embrace:embrace-android-instrumentation-okhttp`.
  2. `build.gradle:29` classpath and `app/build.gradle:12` plugin id → `io.embrace.gradle` (no `swazzler {}` DSL block exists, so no DSL migration).
  3. Remove `sdk_config.startup_moment` from all 10 `embrace-config.json` files (rejected by the 8.x plugin at configuration time).
  4. `CrashReporter.kt`: pass non-null maps to `logMessage` / `logException` / `addEvent` (8.x parameters are non-null; current code passes nullable `chunks.firstOrNull()?.toMap()`, 11 call sites), e.g. `.orEmpty()`.
  5. `CrashReporter.kt`: `Embrace.getInstance()` → `Embrace`; `addSessionProperty(k, v, false)` → `addUserSessionProperty(k, v, PropertyScope.USER_SESSION)`; `removeSessionProperty` → `removeUserSessionProperty`; cache last values of session properties and replay them in `addUserSessionListener { UserSessionActive -> … }` (idempotent, because `UserSessionActive` can fire more than once for the same session id).
  6. Update `CrashReporterTest` (34 tests mock `Embrace.getInstance()` and `addSessionProperty(…, false)`) and `AuthManagerTest`.
- **Pros / Cons:** Pros — one regression cycle, one release, fastest path to the 9.x session model. Cons — build-side and semantic changes ship together; if crash, NDK, network, or session-property data drops after release, the root cause cannot be isolated, and rollback reverts both.
- **Multi-platform consistency impact:** All 10 flavors switch at once; the session-property data definition changes (cleared per new user session instead of per old session) in the same release as the instrumentation changes, so dashboard comparisons before / after mix two variables.
- **Dependencies and risks:** Depends on the Gradle plugin rename working with AGP 8.9.3 and the custom flavor setup (including Huawei `agconnect` flavors); mapping-file upload and NDK symbol upload must keep working; OkHttp capture now depends on the new instrumentation module.
- **Reusability:** The property cache + listener replay in `CrashReporter` is reusable for any future session property.

### Option B: Two-step upgrade (8.4.0 first, then 9.3.1)

- **Approach / architecture:** Step 1 ships 8.4.0 with build-side changes only (session APIs keep their 8.x names and old semantics); after dashboard data is confirmed stable in production, Step 2 ships 9.3.1 with the session API migration and listener replay.

Figure 2: Option B delivery path (yellow = changed in this delivery)

```mermaid
flowchart LR
    subgraph REL1["Release N"]
        BLD["Build config: plugin io.embrace.gradle + embrace-gradle-plugin 8.4.0"]
        DEP["Dependencies: embrace-android-sdk 8.4.0 + instrumentation-okhttp"]
    end
    subgraph REL2["Release N+1"]
        DEP2["Dependencies: embrace-android-sdk 9.3.1"]
        API["CrashReporter: addUserSessionProperty + PropertyScope + UserSessionListener replay"]
        TST["Unit tests: CrashReporterTest / AuthManagerTest"]
    end
    V7["Production on 7.9.2"] --> BLD --> DEP --> DASH1["Embrace Dashboard verification 1"]
    DASH1 --> DEP2 --> API --> TST --> DASH2["Embrace Dashboard verification 2"]
    DASH1 -.->|"telemetry gap found"| RB1["Roll back to 7.9.2 (build side only)"]
    DASH2 -.->|"property gap found"| RB2["Roll back to 8.4.0 (session API only)"]
    classDef changed fill:#fff3cd,stroke:#b8860b
    class BLD,DEP,DEP2,API,TST changed
```

- **Key implementation points:**
  1. Step 1: same changes as Option A items 1–4 but with `embrace = "8.4.0"`; replace `Embrace.getInstance()` with `Embrace`; `CrashReporter` session calls stay `addSessionProperty / removeSessionProperty` (valid in 8.x). Unit tests only change the `Embrace` mock.
  2. Step 2: bump to 9.3.1 and apply Option A items 5–6 (session API rename, `PropertyScope.USER_SESSION`, listener replay, test updates).
- **Pros / Cons:** Pros — each release changes one variable, so any telemetry gap points to a single cause and rollback is narrow; Step 1 is low-risk and can verify plugin, NDK, mapping upload, and OkHttp capture on all flavors. Cons — two regression cycles and two release trains; the 9.x session model arrives one release later.
- **Multi-platform consistency impact:** Step 1 keeps today's session-property data definition, so the dashboard baseline is comparable; the definition change is isolated in Step 2.
- **Dependencies and risks:** Same build-side dependencies as Option A, but validated before session semantics change; depends on two consecutive release slots.
- **Reusability:** Same as Option A; Step 1 also leaves a stable 8.x baseline that other Embrace modules can build on.

### Option C: —

—

### Comparison Matrix

| Dimension | Option A (One-step) | Option B (Two-step) | Option C |
|-----------|---------------------|---------------------|----------|
| Implementation Complexity | Medium (one change set, mixed compile errors) | Low per step / Medium overall | — |
| Multi-Platform Consistency | Medium (two variables change together) | High (one variable per release) | — |
| Performance | Same SDK end state; not measured this cycle | Same end state; not measured this cycle | — |
| Maintainability | High (9.x model sooner) | High (same end state, one release later) | — |
| Dependencies / Risks | High (wide rollback, root cause hard to isolate) | Low (narrow rollback per step) | — |
| Reusability | High | High | — |

## 4. Validation Process (if a PoC exists) — multiple options

No build PoC this cycle (TL decision, 2026-10-20): the build PoC was started for Option 2 Step 1 and stopped before it finished; no APK, unit-test, size, or dashboard data was produced. The static API check below covers both options; build verification moves to the development Story (O-01, O-02).

### Option 1: One-step upgrade to 9.3.1

- **Validation method:** Static API check: compared the Embrace APIs used by `CrashReporter.kt` with `embrace-android-api-9.3.1-sources.jar` and `javap` on `embrace-android-sdk-9.3.1.aar` (Maven Central), and with the official upgrade guide.
- **Demo / data:** `start(Context)`, `isStarted`, `setUserIdentifier`, `addBreadcrumb`, `logMessage(String, Severity, Map)`, `logException(Throwable, Severity, Map, String)`, `createSpan` exist; `Severity`, `spans.ErrorCode`, `spans.EmbraceSpan` keep their packages; `Embrace.getInstance()` still exists (deprecated) alongside `Embrace.INSTANCE`; `addUserSessionProperty(String, String, PropertyScope)`, `removeUserSessionProperty(String)` and `addUserSessionListener(UserSessionListener)` are present; `PropertyScope` = `USER_SESSION` / `PROCESS` / `PERMANENT`; the SDK needs Kotlin ≥ 2.0.21 and bundles okhttp-bom 4.12.0 (project: Kotlin 2.1.10, OkHttp 4.12.0). Build, unit tests, APK size, and dashboard data: not measured.
- **Key conclusions:** Code-level migration is limited to `CrashReporter.kt` (session-property methods, `Embrace.getInstance()`, non-null map arguments) plus configuration; the remaining risk sits in the build side and in property semantics, to be verified during development (O-01).

### Option 2: Two-step upgrade (8.4.0 first, then 9.3.1)

- **Validation method:** Same static API check; plus a partial Step 1 build (8.4.0, `assembleOneTstDebug`, local isolated worktree, not pushed) that was stopped by TL decision after Kotlin compilation and before packaging.
- **Demo / data:** Observed in the partial Step 1 build: (1) the 8.x Gradle plugin rejects `sdk_config.startup_moment` in `embrace-config.json` at configuration time; (2) `CrashReporter.kt` has 11 compile errors where nullable maps are passed to non-null `Map` parameters; (3) after removing `startup_moment` and adding `.orEmpty()`, `compileOneTstDebugKotlin` passed with one deprecation warning (`Embrace.getInstance()`, line 499). Packaging, unit tests, APK size, and dashboard data: not measured.
- **Key conclusions:** The Step 1 changes found so far are small and known; Step 2 code changes are the same as Option 1. Full build and dashboard verification move to development (O-02).

## 5. Selection Conclusion and Recommendation

- **Recommended option:** Option B (two-step: 8.4.0, then 9.3.1). Under the TL's decision criterion (telemetry continuity and rollback risk first), Option B isolates the build-side change (plugin rename, modularization, OkHttp instrumentation module) from the session-semantics change, so each production release changes one variable, and each rollback reverts only that step.
- **Why others declined:** Option A ships two independent risk sources in one release; a telemetry gap after release cannot be attributed, and rollback reverts both. Its only advantage (one fewer regression cycle) is the secondary criterion.
- **Impact on estimation / schedule:** End-state code changes are the same for both options; Option B adds one more regression / dashboard-verification cycle and spans two release trains instead of one. Final points are set by DEV / QA.
- **Story splitting recommendation:** Split into two Stories — Step 1 "[Android] Upgrade Embrace SDK to 8.4.0 (build-side migration)" and Step 2 "[Android] Migrate to Embrace 9.3.1 UserSession APIs". The PO decides whether CNAPP-7514 carries Step 1 or Step 2.

## 6. Open Items and Risks

| Open Item / Risk | Impact | Owner | Due Date |
|------------------|--------|-------|----------|
| O-01 Build verification for 9.3.1 not done this cycle (full flavor build, `jacocoCoverage`, test session with the three properties on the dashboard, properties still present after a new user session) | Moves to the Step 2 development Story as acceptance checks | Android DEV | Step 2 Story |
| O-02 Build verification for 8.4.0 not completed (packaging, all 10 flavors, `jacocoCoverage`, APK size delta, dashboard session / crash / NDK / OkHttp data) | Moves to the Step 1 development Story as acceptance checks | Android DEV | Step 1 Story |
| O-03 Local build prerequisites: Vault key file at repo root and EdgeOne private-repo credentials (or the local stub); `installGitHooks` fails inside a git worktree | Development builds should run on a normal feature branch, or skip `installGitHooks` in a worktree | Android DEV | Step 1 Story |
| O-04 `PropertyScope.USER_SESSION` has no exact equivalent to the old `permanent = false`; `language` is set once at init and Akamai BMP / EAA only on value change | Without the listener replay, properties go missing after a new user session starts; replay must be idempotent | Android DEV | 2026-10-22 |
| O-05 Gradle plugin rename with the custom flavor setup (Huawei `agconnect` flavors) and mapping / NDK symbol upload | A broken upload hides crash deobfuscation in production | Android DEV | 2026-10-22 |
| O-06 HttpURLConnection detailed instrumentation turns off by default in 8.x (lite kept; used in `NetworkModule.kt`, `BaseWebViewClient.kt`) | Request / response body sizes and forwarding for HUC requests no longer captured (accepted by TL) | TL | 2026-10-22 |
| O-07 Two-step plan needs two consecutive release slots | 9.x session model reaches production one release later | TL / PO | 2026-10-22 |

## 7. Review Conclusion

| Conclusion | Action Item | Owner | Due Date |
|------------|-------------|-------|----------|
| | | | |
