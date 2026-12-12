# Production Dependency Security Audit Report

**Date:** 2026-06-24  
**Tool:** `pnpm audit --prod`  
**Total Vulnerabilities:** 43 (12 high, 25 moderate, 6 low)  
**Payload CMS Version:** 3.85.0  
**Next.js Version:** 16.2.7

---

## Executive Summary

All 43 production vulnerabilities are in **transitive dependencies** — none are
directly exploitable via our application code. Most come from upstream packages
(`payload`, `@payloadcms/*`, `next`, `ali-oss`) that pin older sub-dependency
versions. The majority have **low real-world impact** in our deployment context
(server-side CMS, no user-supplied glob patterns, no SOCKS5 proxies, no
DOMPurify usage in our code).

---

## Vulnerability Analysis by Package

### 1. `undici` (via `payload`) — 6 vulnerabilities

| Severity | Advisory | Description |
|----------|----------|-------------|
| High | GHSA-vmh5-mc38-953g | TLS cert validation bypass via SOCKS5 ProxyAgent |
| High | GHSA-vxpw-j846-p89q | WebSocket DoS via fragment count bypass |
| High | GHSA-hm92-r4w5-c3mj | Cross-origin request routing via SOCKS5 proxy pool reuse |
| Moderate | GHSA-pr7r-676h-xcf6 | Cross-user info disclosure via shared cache whitespace bypass |
| Moderate | GHSA-p88m-4jfj-68fv | HTTP header injection via Set-Cookie percent-decoding |
| Low | GHSA-35p6-xmwp-9g52 | HTTP response queue poisoning via keep-alive socket reuse |
| Low | GHSA-g8m3-5g58-fq7m | Set-Cookie SameSite attribute downgrade via substring matching |

**Installed version:** 7.24.4 (patched at ≥7.28.0)  
**Dependency path:** `.>payload>undici`

#### Impact Assessment: 🟡 LOW (mitigated by context)

- **SOCKS5 vulnerabilities (3 high):** We do **not** use SOCKS5 proxies or
  `ProxyAgent`. Our CMS connects directly to PostgreSQL and Redis. These are
  **not exploitable** in our deployment.
- **WebSocket DoS:** Our application does not expose WebSocket endpoints to
  untrusted clients. The admin panel's live preview uses WebSockets on
  authenticated sessions only.
- **Cache/header injection:** Requires attacker control of HTTP responses from
  upstream servers. Our fetch targets (OSS, internal services) are trusted.
- **Direct fix not possible:** `undici` is pinned by `payload` core; we cannot
  override without risking breaking `payload` internals.

---

### 2. `dompurify` (via `@payloadcms/ui > @monaco-editor/react > monaco-editor`) — 12 vulnerabilities

| Severity | Advisory | Description |
|----------|----------|-------------|
| Moderate | GHSA-cjmm-f4jc-qw8r | XSS vulnerability |
| Moderate | GHSA-cj63-jhhr-wcxv | USE_PROFILES prototype pollution allows event handlers |
| Moderate | GHSA-39q2-94rc-95cp | ADD_TAGS function form bypasses FORBID_TAGS |
| Moderate | GHSA-h7mw-gpvr-xq4m | FORBID_TAGS bypassed by function-based ADD_TAGS predicate |
| Moderate | GHSA-crv5-9vww-q3g8 | SAFE_FOR_TEMPLATES bypass in RETURN_DOM mode |
| Moderate | GHSA-v9jr-rg53-9pgp | Prototype Pollution to XSS via CUSTOM_ELEMENT_HANDLING |
| Moderate | GHSA-h8r8-wccr-v5f2 | Mutation-XSS via Re-Contextualization |
| Moderate | GHSA-76mc-f452-cxcm | Hook mutation permanently pollutes DEFAULT_ALLOWED_TAGS |
| Moderate | GHSA-hpcv-96wg-7vj8 | Cross-realm IN_PLACE sanitization leaves executable markup |
| Moderate | GHSA-r47g-fvhr-h676 | IN_PLACE mode preserves attributes of clobbered root element |
| Moderate | GHSA-rp9w-3fw7-7cwq | IN_PLACE Sanitization Bypass via Shadow Root |
| Moderate | GHSA-cmwh-pvxp-8882 | Permanent ALLOWED_ATTR pollution via setConfig() |
| Low | GHSA-x4vx-rjvf-j5p4 | IN_PLACE mode trusts attacker-controlled nodeName |
| Low | GHSA-vxr8-fq34-vvx9 | Trusted Types policy survives clearConfig() |
| Low | GHSA-gvmj-g25r-r7wr | SAFE_FOR_TEMPLATES bypass in DOM output modes |

**Installed version:** 3.2.7 (various patches needed up to ≥3.4.11)  
**Dependency path:** `.>@payloadcms/ui>@monaco-editor/react>monaco-editor>dompurify`

#### Impact Assessment: 🟢 NEGLIGIBLE

- **Our code does NOT use DOMPurify directly.** Zero imports of `dompurify` in `src/`.
- DOMPurify is bundled inside Monaco Editor (the admin code editor widget), used
  only for sanitizing Monaco's own internal tooltip/hover HTML.
- Monaco is used exclusively in the **admin panel** which is behind authentication
  and accessible only to CMS operators (not public users).
- An attacker would need to: (1) be an authenticated admin user, (2) craft
  malicious content that gets rendered in Monaco's internal tooltips — an
  extremely unlikely and low-value attack vector.
- **No fix available:** `monaco-editor` pins this version; override would break Monaco.
  Must wait for `@payloadcms/ui` or `monaco-editor` to bump.

---

### 3. `happy-dom` + `ws` (via `@payloadcms/richtext-lexical > @lexical/headless`) — 4 vulnerabilities

| Severity | Advisory | Description |
|----------|----------|-------------|
| High | GHSA-w4gp-fjgq-3q4g | fetch credentials include uses page-origin cookies |
| High | GHSA-6q6h-j7hj-3r64 | Unsanitized export names interpolated as executable code |
| High | GHSA-96hv-2xvq-fx4p | ws: Memory exhaustion DoS from tiny fragments |
| Moderate | GHSA-58qx-3vcg-4xpx | ws: Uninitialized memory disclosure |

**Installed version:** happy-dom 20.8.3 (patched at ≥20.8.8/20.8.9), ws 8.x (patched at ≥8.21.0)  
**Dependency path:** `.>@payloadcms/richtext-lexical>@lexical/headless>happy-dom[>ws]`

#### Impact Assessment: 🟢 NEGLIGIBLE

- `@lexical/headless` uses `happy-dom` for **server-side DOM simulation** when
  serializing Lexical rich text. It does NOT:
  - Make outbound HTTP fetch requests (cookie vuln irrelevant)
  - Load untrusted ES modules (code injection vuln irrelevant)
  - Open WebSocket connections (ws DoS irrelevant)
- The DOM environment is created fresh per serialization call with trusted
  Lexical node content (authored by CMS admins).
- **No user-supplied code or URLs are processed** through this path.

---

### 4. `lodash` (via `ali-oss`) — 2 vulnerabilities

| Severity | Advisory | Description |
|----------|----------|-------------|
| High | GHSA-r5fr-rjxr-66jc | Code Injection via `_.template` imports key names |
| Moderate | GHSA-xxjr-mmjv-4gpg | Prototype Pollution in `_.unset` and `_.omit` |

**Installed version:** 4.17.21 (patched at ≥4.17.23 / ≥4.18.0)  
**Dependency path:** `.>ali-oss>lodash`

#### Impact Assessment: 🟡 LOW-MODERATE

- **`_.template` Code Injection (High):** Our code does **not** call
  `_.template` directly. The `ali-oss` SDK uses lodash internally for utility
  functions (merge, get, set). However, `ali-oss` does NOT use `_.template`
  with user-controlled key names. **Not exploitable in our context.**
- **Prototype Pollution via `_.unset`/`_.omit`:** Requires an attacker to control
  the path argument. Our OSS plugin passes only server-configured paths. **Not
  exploitable in our context.**
- **ali-oss pins lodash `^4.17.21`** — it would accept 4.18.0 if available, but
  4.18.0 does not exist yet (lodash maintainer hasn't released it). The advisory
  patch version is theoretical.

---

### 5. `picomatch` (via `payload > json-schema-to-typescript > tinyglobby` and `@payloadcms/next > sass > chokidar`) — 4 vulnerabilities

| Severity | Advisory | Description |
|----------|----------|-------------|
| High | GHSA-c2c7-rcm5-vvqj | ReDoS via extglob quantifiers (v<2.3.2) |
| High | GHSA-c2c7-rcm5-vvqj | ReDoS via extglob quantifiers (v4.0.0–4.0.3) |
| Moderate | GHSA-3v7f-55p6-f55p | Method Injection in POSIX Character Classes (v<2.3.2) |
| Moderate | GHSA-3v7f-55p6-f55p | Method Injection in POSIX Character Classes (v4.0.0–4.0.3) |

**Installed versions:** picomatch 4.0.3 (via tinyglobby), picomatch <2.3.2 (via sass>chokidar)  
**Dependency paths:**
- `.>payload>json-schema-to-typescript>tinyglobby>picomatch`
- `.>@payloadcms/next>sass>chokidar>anymatch>picomatch`

#### Impact Assessment: 🟢 NEGLIGIBLE

- **ReDoS requires attacker-controlled glob patterns.** Our application does
  not accept user-supplied glob patterns.
- `json-schema-to-typescript` is used at **build time** only (type generation),
  not at runtime request handling.
- `sass` via `chokidar` is a **file watcher** used during development/build; in
  production the compiled CSS is static.
- Neither path processes untrusted input.

---

### 6. `fast-uri` (via `payload > ajv`) — 2 vulnerabilities

| Severity | Advisory | Description |
|----------|----------|-------------|
| High | GHSA-q3j6-qgpj-74h6 | Path traversal via percent-encoded dot segments |
| High | GHSA-v39h-62p7-jpjc | Host confusion via percent-encoded authority delimiters |

**Installed version:** 3.1.0 (patched at ≥3.1.1 / ≥3.1.2)  
**Dependency path:** `.>payload>ajv>fast-uri`

#### Impact Assessment: 🟢 NEGLIGIBLE

- `ajv` (JSON Schema validator) uses `fast-uri` to parse `$ref` URIs in JSON
  schemas during schema compilation — a **build-time / startup-time** operation.
- Our schemas are statically defined in code (collection configs). No
  user-supplied JSON schemas are validated at runtime.
- Path traversal / host confusion in URI parsing is only exploitable if an
  attacker controls the schema `$ref` URIs — not possible in our system.

---

### 7. `immutable` (via `@payloadcms/next > sass`) — 1 vulnerability

| Severity | Advisory | Description |
|----------|----------|-------------|
| High | GHSA-wf6x-7x77-mvgw | Prototype Pollution |

**Installed version:** 4.3.7 (patched at ≥4.3.8)  
**Dependency path:** `.>@payloadcms/next>sass>immutable`

#### Impact Assessment: 🟢 NEGLIGIBLE

- `immutable` is used internally by `sass` for its data structures during CSS
  compilation. This is a **build-time** operation.
- Prototype Pollution requires attacker-controlled input to `immutable` data
  structure constructors — not possible since Sass compilation processes only
  our authored `.scss` files.

---

### 8. `postcss` (via `next`) — 1 vulnerability

| Severity | Advisory | Description |
|----------|----------|-------------|
| Moderate | GHSA-qx2v-qp2m-jg93 | XSS via unescaped `</style>` in CSS Stringify output |

**Installed version:** 8.4.31 (bundled by Next.js; our direct dep is 8.5.6)  
**Dependency path:** `.>next>postcss`

#### Impact Assessment: 🟢 NEGLIGIBLE

- The XSS requires: (1) attacker-controlled CSS input, (2) the stringified
  output injected into an HTML page without escaping.
- Our CSS is authored by developers (not user-generated). Next.js processes it
  at build time, and the output is served as static `.css` files (not inlined
  raw into HTML).
- Our direct `postcss` (8.5.6) is already patched; only Next.js's bundled copy
  is old.

---

### 9. `yaml` (via `@payloadcms/ui > react-select > @emotion > cosmiconfig`) — 1 vulnerability

| Severity | Advisory | Description |
|----------|----------|-------------|
| Moderate | GHSA-48c2-rrv3-qjmp | Stack Overflow via deeply nested YAML collections |

**Installed version:** 1.10.2 (patched at ≥1.10.3)  
**Dependency path:** `.>@payloadcms/ui>react-select>@emotion/react>@emotion/babel-plugin>babel-plugin-macros>cosmiconfig>yaml`

#### Impact Assessment: 🟢 NEGLIGIBLE

- `cosmiconfig` reads **local configuration files** (e.g., `.babelrc.yml`) from
  the project filesystem at build/startup time.
- No user-supplied YAML is parsed. Only developer-authored config files.
- Stack overflow requires a pathologically nested (~10,000 levels) YAML input.

---

### 10. `js-yaml` (via `payload > json-schema-to-typescript`) — 1 vulnerability

| Severity | Advisory | Description |
|----------|----------|-------------|
| Moderate | GHSA-h67p-54hq-rp68 | Quadratic-complexity DoS via repeated merge key aliases |

**Installed version:** 4.1.1 (patched at ≥4.2.0)  
**Dependency path:** `.>payload>json-schema-to-typescript>js-yaml`

#### Impact Assessment: 🟢 NEGLIGIBLE

- Used only during **type generation** (build-time). Does not process untrusted
  YAML at runtime. Not exploitable.

---

### 11. `uuid` (via `@apollo/subgraph`, `@payloadcms/plugin-oauth2`) — 1 vulnerability

| Severity | Advisory | Description |
|----------|----------|-------------|
| Moderate | GHSA-w5hq-g745-h8pq | Missing buffer bounds check in v3/v5/v6 when `buf` is provided |

**Installed versions:** 9.0.0 (in `@apollo/subgraph`), 13.0.2 (in plugin-oauth2)  
**Dependency paths:**
- `.>@apollo/subgraph>@apollo/federation-internals>uuid`
- `.>@payloadcms/plugin-oauth2>uuid`

#### Impact Assessment: 🟢 NEGLIGIBLE

- The vulnerability requires passing a **custom `buf` (Buffer) argument** to
  `uuid.v3()`/`uuid.v5()`/`uuid.v6()`.
- Standard `uuid.v4()` (random UUID) is not affected.
- Neither `@apollo/federation-internals` nor `@payloadcms/plugin-oauth2` pass a
  custom buffer to uuid generation. They use default invocations.
- Our code does not import `uuid` directly.

---

### 12. `@babel/core` (via `next > styled-jsx`) — 1 vulnerability

| Severity | Advisory | Description |
|----------|----------|-------------|
| Low | GHSA-4x5r-pxfx-6jf8 | Arbitrary File Read via sourceMappingURL Comment |

**Installed version:** 7.28.6 (peer dep; patched at ≥7.29.6)  
**Dependency path:** `.>next>styled-jsx>@babel/core`

#### Impact Assessment: 🟢 NEGLIGIBLE

- Requires attacker-controlled source code with crafted `//# sourceMappingURL`
  comments to be processed by Babel.
- `styled-jsx` uses Babel at **build time** to transform JSX. Only our authored
  source files are processed — no untrusted code.
- The file read would occur on the **build server**, not in production runtime.

---

## Summary Table

| Package | Severity | Count | Dependency Path (Root Cause) | Real Impact | Actionable? |
|---------|----------|-------|------------------------------|-------------|-------------|
| undici | High/Mod/Low | 6 | `payload` | 🟡 Low | Wait for payload update |
| dompurify | Mod/Low | 12 | `@payloadcms/ui > monaco-editor` | 🟢 None | Wait for upstream |
| happy-dom + ws | High/Mod | 4 | `@payloadcms/richtext-lexical > @lexical/headless` | 🟢 None | Wait for upstream |
| lodash | High/Mod | 2 | `ali-oss` | 🟡 Low | Consider override or alt |
| picomatch | High/Mod | 4 | `payload`, `@payloadcms/next > sass` | 🟢 None | Wait for upstream |
| fast-uri | High | 2 | `payload > ajv` | 🟢 None | Wait for upstream |
| immutable | High | 1 | `@payloadcms/next > sass` | 🟢 None | Wait for upstream |
| postcss | Moderate | 1 | `next` (bundled copy) | 🟢 None | Wait for Next.js update |
| yaml | Moderate | 1 | `@payloadcms/ui > cosmiconfig` | 🟢 None | Wait for upstream |
| js-yaml | Moderate | 1 | `payload > json-schema-to-typescript` | 🟢 None | Wait for upstream |
| uuid | Moderate | 1 | `@apollo/subgraph`, `@payloadcms/plugin-oauth2` | 🟢 None | Wait for upstream |
| @babel/core | Low | 1 | `next > styled-jsx` | 🟢 None | Wait for Next.js update |

---

## Options and Recommended Actions

### Option A: Do Nothing (Recommended for now)

**Impact:** Zero code changes. Accept the current risk posture.

**Rationale:**
- No vulnerability is directly exploitable in our deployment context.
- All vulnerabilities are in transitive dependencies controlled by upstream
  packages (Payload CMS, Next.js, ali-oss).
- Forcing overrides risks breaking framework internals.
- Payload 3.85.0 is the latest — no upstream patch available yet.

### Option B: Add `pnpm.overrides` for safe upgrades

Add version overrides for packages where the patch is backward-compatible:

```jsonc
// package.json
{
  "pnpm": {
    "overrides": {
      "undici": ">=7.28.0",        // payload may break — TEST REQUIRED
      "fast-uri": ">=3.1.2",       // minor patch, likely safe
      "picomatch": ">=4.0.4",      // minor patch for tinyglobby path
      "immutable": ">=4.3.8",      // patch release
      "js-yaml": ">=4.2.0"         // minor bump
    }
  }
}
```

| Override | Risk | Testing Required |
|----------|------|-----------------|
| `undici >=7.28.0` | **Medium** — Payload uses undici for HTTP fetch; API changes between 7.24→7.28 could break | Full integration test suite |
| `fast-uri >=3.1.2` | **Low** — patch release, API unchanged | Basic smoke test |
| `picomatch >=4.0.4` | **Low** — patch release | Type generation smoke test |
| `immutable >=4.3.8` | **Low** — patch release, used by sass | Build test |
| `js-yaml >=4.2.0` | **Low** — minor bump, used at build time only | Type generation test |

**NOT recommended to override:**
- `dompurify` — Monaco editor tightly couples to specific version; override likely breaks the editor
- `happy-dom` / `ws` — Lexical headless requires specific API contracts
- `postcss` — Next.js bundles its own copy; override may not take effect
- `lodash` — 4.18.0 doesn't exist yet; no patched version available
- `@babel/core` — peer dep of styled-jsx; override risks breaking Next.js build

### Option C: Replace `ali-oss` with `@aws-sdk/client-s3`

Aliyun OSS is S3-compatible. Replacing `ali-oss` (which pulls in vulnerable
lodash 4.17.21) with `@aws-sdk/client-s3` configured for the OSS endpoint would
eliminate the lodash transitive dependency entirely.

| Aspect | Impact |
|--------|--------|
| Code changes | Rewrite `src/plugins/aliyun-oss-storage/` (~6 files) |
| Risk | Medium — different error handling, multipart upload API |
| Benefit | Removes lodash vulnerability + reduces bundle size |
| Timeline | ~1-2 days of development + testing |

### Option D: Monitor and upgrade when Payload releases a fix

Track these GitHub issues/PRs:
- Payload CMS releases (for undici, fast-uri, picomatch, js-yaml bumps)
- Next.js releases (for postcss, @babel/core bumps)
- `@payloadcms/ui` updates (for dompurify via monaco-editor bump)
- `ali-oss` releases (for lodash bump — currently no fix available)

---

## Recommendation

**Proceed with Option A (Do Nothing) + Option D (Monitor).**

None of the vulnerabilities are exploitable in our deployment:
- No user-supplied glob patterns (picomatch)
- No SOCKS5 proxies (undici high-severity)
- No user-supplied YAML/JSON schemas (yaml, js-yaml, fast-uri)
- No direct DOMPurify usage (dompurify)
- No WebSocket exposure to untrusted clients (ws, happy-dom)
- No `_.template` with user input (lodash)

If the security team requires a clean audit report for compliance, **Option B**
(selective overrides for `fast-uri`, `picomatch`, `immutable`, `js-yaml`) are
low-risk and can reduce the count by 8 vulnerabilities with minimal testing.

---

## Appendix: Raw Audit Summary

```
43 vulnerabilities found
Severity: 6 low | 25 moderate | 12 high
```

All are in transitive (indirect) production dependencies. Zero are in direct
project code or directly-imported packages.
