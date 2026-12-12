# cncms-harness — agent guide

This repo is **Harness CD configuration + raw Kubernetes manifests** for deploying to Alibaba Cloud ACK (Alibaba Cloud Kubernetes). The application source code lives elsewhere.

## Repo layout

```
.harness/orgs/cnexperience/projects/cncms/
  pipelines/         — Harness CD pipelines (CDONLY.yaml is the generic one)
  services/          — Harness service definitions (K8sManifest or HelmChart)
  envs/              — Environment definitions (dev/test/perf/stg/prod)
  infrastructure-definitions/  — Cluster connections, one per env+region
  connectors/        — K8s cluster connector configs (ServiceAccount auth)
  overrides/         — Env-level Helm overrides (one per env)
manifests/
  db-jobs/           — DB backup CronJob (ConfigMap + CronJob multi-doc YAML)
  travelpartner-ingress/  — Travelpartner Ingress + cert-manager Certificate
  mi-lz-ack-override-values.yaml  — Helm override values for main CMS app
scripts/
  rrsa-test/         — RRSA OSS access validation scripts
```

## Deployment

All K8s manifests in this repo are deployed through **Harness CD-ONLY pipeline**:
- Service ref `travelpartneringress` → `manifests/travelpartner-ingress/<+env.name>/ingress.yaml`
- Service ref `cmsdbbackup` → `manifests/db-jobs/<+env.name>/cms-db-backup.yaml`
- Service ref `cncms` / `cncmsmigration` / `didi_renderer` → Helm Chart from `workflow-automation/mgp-helm` with overrides from `manifests/mi-lz-ack-override-values.yaml`

**Service pattern** — `K8sManifest` type services:
- connector: `org.git`, repo: `cncms-harness`, branch: `<+input>`
- No `namespace` in manifests; Harness injects it from the infra definition

## Cluster access (manual testing)

```sh
kubectl --kubeconfig ~/work/marriott/PingID-Shared-K8s-Configs.yaml -n cnexp-cncms-dev <command>
```

Environments → namespaces:
- dev: `cnexp-cncms-dev`
- test: `cnexp-cncms-test`
- perf: `cnexp-cncms-perf`
- stg: `cnexp-cncms-stg`

Create manual Job from CronJob:
```sh
kubectl create job --from=cronjob/<name> <job-name> -n <ns>
```

## CMS DB backup CronJob

- Runs daily at 02:00 Asia/Shanghai (`timeZone: Asia/Shanghai`)
- Image: `cnexperience-cncms-db-backup:1.0.0` (pre-built with node, npm, pg_dump, ali-oss, @alicloud/credentials)
- Service account: `cnexp-cncms-dev-rrsa` — `ALIBABA_CLOUD_*` env vars and RRSA token volume injected automatically by ACK RRSA webhook
- Backup: `pg_dump` → gzip → `oss://mi-cms-dev/db-backups/<timestamp>.sql.gz` (private ACL)
- Container runs as non-root (UID 10001); `allowPrivilegeEscalation: false`, `drop: [ALL]`
- Script is in `ConfigMap/cms-db-backup-script`

## RRSA auth (Alibaba Cloud)

OIDC-based auth for accessing OSS/STS. The service account annotation `pod-identity.alibabacloud.com/role-name` triggers automatic injection of:
- `ALIBABA_CLOUD_ROLE_ARN`, `ALIBABA_CLOUD_OIDC_PROVIDER_ARN`, `ALIBABA_CLOUD_OIDC_TOKEN_FILE`
- `ALIBABA_CLOUD_STS_ENDPOINT`, `ALIBABA_CLOUD_STS_REGION`, `ALIBABA_CLOUD_VPC_ENDPOINT_ENABLED`
- OIDC token projected volume at `/var/run/secrets/ack.alibabacloud.com/rrsa-tokens`

Do **not** set these env vars or volumes manually in manifests.

Node.js example: `@alicloud/credentials` with `type: "oidc_role_arn"`, then `ali-oss` with STS credentials.

## Dockerfile quirks (Alpine + China)

Base image: `artifactory.marriott.com/cnexperience-docker-local/alpine:edge` (or `artifactory-globalcn.edge.ali.marriott.com/...`).

Alpine packages must use `http://mirrors.aliyun.com/alpine/edge/...` (not HTTPS, cert chain breaks).
npm must use `registry.npmmirror.com` + `strict-ssl false` (self-signed chain).
Must create non-root user and `USER` for Aqua compliance (fail on `root_user` in `MI-Global-Image-Assurance-Policy`).
