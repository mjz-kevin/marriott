# DB Jobs

Kubernetes manifests for database-related batch jobs and CronJobs.

## Contents

- `dev/` — Environment-specific manifests (dev).
- `Dockerfile` — Build image for the CronJob container with pre-installed dependencies (node, npm, postgresql-client, ali-oss).

## CronJobs

### cms-db-backup

A CronJob that runs daily at 02:00 CST to back up the CMS PostgreSQL database and upload the compressed dump to Alibaba Cloud OSS.

- **Image**: `artifactory-globalcn.edge.ali.marriott.com/cnexperience-docker-local/cnexperience-cncms-db-backup:1.0.0`
- **Auth**: RRSA (RAM Roles for Service Accounts) — the pod uses the `cnexp-cncms-dev-rrsa` service account. `ALIBABA_CLOUD_*` env vars and OIDC token volume are injected automatically by the ACK RRSA webhook.
- **Backup path**: `oss://mi-cms-dev/db-backups/cms-db-backup-<timestamp>.sql.gz`
- **ACL**: private

## Deployment

Deploy via Harness CD-ONLY pipeline with service ref `cmsdbbackup`.
