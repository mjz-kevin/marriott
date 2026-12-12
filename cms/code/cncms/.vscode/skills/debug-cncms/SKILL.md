---
name: debug-cncms
description: 'Use this skill whenever the user reports a runtime bug or unexpected behavior in cncms — failed requests, broken auth/login/logout, wrong UI state, 5xx errors, hanging actions, unexpected redirects, "X is broken", "I can''t do Y", "why did the server Z". Also use when a deployed-env migration is failing (e.g. dev/test/stg `cncms-db-migrate-*` pods in Error / CrashLoopBackOff) and the failure depends on real env data — this skill has the workflow to clone the affected env''s DB locally and reproduce. MUST be invoked when the user attaches a HAR file, posts a DevTools screenshot, or references pod logs. Do not start debugging by reading source or running shell commands until this skill is loaded.'
user-invocable: true
---

# Debug cncms

For runtime bugs only. If the question is answerable by reading source, skip this skill.

Also use for **failed deployed migrations** when the failure depends on real env data — see "Cloning a deployed DB locally" under Patterns. Default migration work uses a fresh local DB; only clone the env's DB when needed (cloning is heavy and slow).

## Inputs to collect before diagnosing

1. **HAR** — ask for `Network → Export HAR` covering the failing action. Required unless the user already attached one or the bug is purely visual, or server-side (no browser involved).
2. **Where it ran**:
   - Localhost the user launched → ask for the server's stdout/stderr.
   - Localhost you launched → read the bash background output.
   - Deployed env → fetch pod logs (see below). Confirm the env if ambiguous.

Ask only for what's missing.

## Reading HARs — gotchas

Chrome's "Export HAR" sanitizes by default: request `Cookie` headers are dropped and response `Set-Cookie` headers are redacted. A HAR showing zero cookies in both directions means **the export was sanitized**, not that cookies are missing on the wire. Cross-check with DevTools → Application → Cookies, or ask for a `curl -v` repro, before blaming the network/CDN.

When `Set-Cookie` evidence is decisive (login/logout/session bugs), say so up front and request a non-sanitized capture rather than guessing.

## Deployed envs

Kubeconfig lives next to this skill at `kubectl-config/PingID-Shared-K8s-Configs.yaml`. Namespaces: `cnexp-cncms-{dev,test,stg,perf}`. Public hosts follow `dxp-{env}.mar.riott.com.cn`.

```
KUBECONFIG=.vscode/skills/debug-cncms/kubectl-config/PingID-Shared-K8s-Configs.yaml
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> get pods
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> logs --timestamps <pod>
```

The app pod is `cncms-*` (skip `debug*`, `*-renderer`, `*migration`). Always pass `--timestamps`; correlate against HAR `startedDateTime` (UTC). If the pod's `AGE` is less than the time since the failure, prior-container logs are gone — ask the user to reproduce, then tail `-f`.

Next.js prints nothing per-request by default. Silence in logs ≠ request didn't arrive. If the plugin under suspicion has a `debug` flag (e.g. `oAuth2Plugin({ debug: true })`), suggest enabling it before the next repro.

## Workflow

HAR, pod logs, and source are all first-class evidence — read them together. Identify the env from the HAR hostname (`dxp-{env}.mar.riott.com.cn` → namespace `cnexp-cncms-{env}`). Scan logs around the failure timestamp for anomalies (errors, stack traces, suspicious silence) — don't skip just because the HAR looks self-explanatory. Read the relevant source paths (own code under `src/`, plus the actual library code in `node_modules/`) to confirm what the failing response or log line means; an error message alone is rarely enough to pin the cause. Form a hypothesis, state what would falsify it.

Before trusting local source against a deployed bug, confirm the deployed commit. Ask the user which branch/commit the server is running and compare to the local checkout — they often diverge, and `git diff <deployed-sha>..HEAD` will show what the local tree has that prod doesn't (or vice versa). Flag the mismatch explicitly when it could change the answer.

If the HAR is sanitized in a way that matters (see the gotcha above), request a better capture instead of speculating.

## Cluster constraints

These clusters enforce **PodSecurity (restricted)** + a Gatekeeper image-allowlist (`allow-artifactory-images`). `kubectl run` with a public image (e.g. `postgres:17-alpine`) is rejected. Don't try to spin up ad-hoc pods.

Use what's already running:

- **`debug-*` pod** (image: `artifactory-globalcn.edge.ali.marriott.com/cnexperience-docker-local/alpine:edge`): Alpine with root, `apk add` works. Suitable for ad-hoc tools (psql, pg_dump, jq, base64) — install temporarily with `apk add --no-cache <pkg>`.
- **`cncms-*` app pod**: has the env vars from the `dev-cncms` (or env-equivalent) secret mounted, but the container is a Node app image without DB CLI tools. Don't install into it.

`kubectl exec` (and `kubectl cp`) streaming **silently truncates large outputs** — see the cloning pattern for the gzip workaround.

## Patterns

### Cloning a deployed DB locally (only when diagnosing migration / data-dependent bugs)

Reach for this only when the bug depends on real env data (e.g. failing migration with FK violations against existing rows). For ordinary feature work, a fresh local DB is faster.

The debug pod has root + `apk` access; the cncms app pod has `DATABASE_URL` in its env via the `dev-cncms` secret. Combine them: pipe the secret's URL pod-to-pod so credentials never land in your transcript.

```bash
KUBECONFIG=.vscode/skills/debug-cncms/kubectl-config/PingID-Shared-K8s-Configs.yaml

# 1. Install pg_dump 17 into the debug pod (server is on 17.x — version match required).
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> exec debug-<hash> -- \
  apk add --no-cache postgresql17-client

# 2. Dump to a file INSIDE the pod (don't stream over kubectl exec stdout — it truncates).
#    The DB URL is base64-decoded inside the pod, never reaches your shell.
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> get secret <env>-cncms \
  -o jsonpath='{.data.DATABASE_URL}' | \
  kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> exec -i debug-<hash> -- \
  sh -c 'DATABASE_URL=$(base64 -d); /usr/libexec/postgresql17/pg_dump --no-owner --no-privileges "$DATABASE_URL" > /tmp/dump.sql 2> /tmp/dump.err'

# 3. Confirm the in-pod dump is complete (file must end with the \unrestrict marker).
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> exec debug-<hash> -- tail -1 /tmp/dump.sql
#    Expect: \unrestrict <token>

# 4. Gzip in the pod, then cp the small file out (raw kubectl cp also truncates).
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> exec debug-<hash> -- gzip -f /tmp/dump.sql
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> cp debug-<hash>:/tmp/dump.sql.gz /tmp/dump.sql.gz
gunzip -kf /tmp/dump.sql.gz

# 5. Restore into a fresh local DB (drop + create + load — never restore on top of dirty state).
docker exec cncms-postgres-1 psql -U shared_pg_user -d postgres \
  -c "DROP DATABASE IF EXISTS cncms_db_<env>_clone;" \
  -c "CREATE DATABASE cncms_db_<env>_clone;"
docker exec -i cncms-postgres-1 psql -U shared_pg_user -d cncms_db_<env>_clone < /tmp/dump.sql
```

Tips:

- **Match `pg_dump` major version to the server version.** Mismatch errors look like `aborting because of server version mismatch`. Alpine's `postgresql<N>-client` packages can coexist; reach for the specific path (`/usr/libexec/postgresql17/pg_dump`) to be unambiguous.
- **Completeness check.** A truncated dump ends mid-COPY without `\unrestrict` (PG17) or `-- PostgreSQL database dump complete --` (older). Files of suspicious length (much smaller than expected) are a red flag — re-run with the gzip pipeline.
- **Fresh DB per iteration.** When testing a migration fix repeatedly, drop and re-create the local DB and reload the dump each time. Partially-migrated state from a previous failed attempt will give misleading results on the next run.

### Borrowing the pod's RRSA identity locally (OSS bugs)

When debugging OSS upload/permission issues against the same bucket the cluster uses, give your local server the cluster's RRSA identity instead of the local AK/SK. Pull the projected OIDC token from the running pod, point `.env` at it, restart `pnpm dev`.

```
kubectl --kubeconfig "$KUBECONFIG" -n cnexp-cncms-<env> exec <cncms-pod> -c cncms-app -- \
  cat /var/run/secrets/ack.alibabacloud.com/rrsa-tokens/token > /tmp/cncms-rrsa-token
```

The JWT has a ~1 hour TTL. When uploads start failing again, re-run the `cat ... > /tmp/cncms-rrsa-token` step — no restart needed; the plugin re-reads the file on each STS refresh.

## Don't forget the client

Server logs + source explain server behavior, not the browser's state. Stale client state (old cookies, localStorage, service workers, IndexedDB) is a frequent root cause and won't show in any HAR or pod log. Before concluding it's a server bug — especially if the symptom is reproducible only for this user/browser, or the HAR shows the client doing something the current server code shouldn't have asked for — suggest **DevTools → Application → Clear site data** and a fresh repro.

## Notes

- If `kubectl-config/PingID-Shared-K8s-Configs.yaml` is missing, or kubectl is missing, download it from the [Kubernetes Access Guide](https://marriottcloud.atlassian.net/wiki/spaces/CMI/pages/3664183708/Kubernetes+Access+Guide). That guide points to the [cluster inventory page](https://docs.cld.marriott.com/docs/k8s/inventory/clusters/); open it and click the **KUBECONFIG** button to download the YAML file.
