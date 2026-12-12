# China Local CMS

README for humans.

This project is based on [Payload CMS](https://payloadcms.com/), a code first CMS built with Next.js and TypeScript. It was bootstrapped using `pnpx create-payload-app -n cncms -t blank --use-pnpm`.

Recommend full Linux / macOS development environment for this project, for Windows users, WSL is recommended.

## Technical Overview

Here we describe the key technologies, for detailed development instructions, please read [AGENTS.md](AGENTS.md).

1. `AGENTS.md` please keep it updated with latest development instructions and best practices. Make sure this file is picked up by your coding agent.
2. `pnpm` is used exclusively for package management.
3. `Playwright` is used for E2E testing.
4. `Vite` is only used for integration test, no need to use the React component test now, focus on API tests for now.

### Documentation

- Development instructions: [./AGENTS.md](AGENTS.md).
- Business and feature documentation: [Project Charter-CMS](https://marriottcloud.atlassian.net/wiki/spaces/CNENGG/pages/2902754524/Project+Charter-CMS), the whole CMS folder is for local CMS initiative.
- General Payload CMS official coding instructions: `./docs/payload_docs`, you need to run `node scripts/download-docs-full.js` to prepare it.

### Subgraph Architecture

```
┌────────────────────┐
│  Payload Modeling  │
└─────────┬──────────┘
          ▼
┌────────────────────┐
│  Code Generation   │
└─────────┬──────────┘
          ▼
┌────────────────────┐    ┌───────┐
│  Runtime Subgraph  │───►│ Cache │
└─────────┬──────────┘    └───────┘
          ▼
┌────────────────────┐
│     Database       │
└────────────────────┘
```

1. **Payload Modeling** — Collections, globals, and fields defined in `src/collections/`. Source of truth for all data shapes.
2. **Code Generation** (`src/federation/generated/`) — Generated SDL typedefs, reference resolvers, relationship resolvers, and codegen mappers. See docs for generation instructions.
3. **Runtime Subgraph** (`src/app/(payload)/api/subgraph/route.ts`, `src/federation/`) — Hand-crafted query modules merged with generated entity types via `defineFedQuery`.
4. **Cache** (`plugins/cache-manager/`) — Shared Keyv(Redis) cache with DataLoader batching, exact-key invalidation hooks, and read-through caching.

## Local Development Setup

1. Clone repo

```bash
git clone git@git.marriott.com:cnexperience/cncms.git
```

2. Ready local database services (recommended)

Use the root-level `docker-compose.yml` for development services:

```bash
cd cncms
# First time only: create local env file used by docker compose
cp .env.example .env

# Start DBs from project root
docker compose up -d

# pgAdmin UI (for Postgres admin):
# http://127.0.0.1:45050
```

3. Install Dependencies

Use corepack to ensure correct pnpm version.

```bash
cd cncms
# enable package manager used by project (pnpm), corepack comes built-in with Node.js
# this will create a global proxy for pnpm
corepack enable
# then you can run pnpm commands

# Payload enterprise plugins from private npm registry.
# edit project_root/.npmrc with:
# //registry.npmjs.org/:_authToken=

pnpm install
pnpm run test:e2e:install

# If you run `pnpm dev` on your host machine, set DATABASE_URL in .env to:
# DATABASE_URL=postgresql://shared_pg_user:shared_pg_password@127.0.0.1:45432/cncms_db
```

4. Run the project

```bash
pnpm dev
```

## Configuration

### OSS Configuration

Media storage uses Aliyun OSS via the in-tree `aliyun-oss-storage` plugin
(`src/plugins/aliyun-oss-storage`), which wraps `ali-oss` and
`@alicloud/credentials`. Credentials are resolved automatically from env vars
through Aliyun's default provider chain — RRSA in clusters, static AK/SK locally.

#### Bucket / behavior

```bash
OSS_BUCKET=your-bucket-name
OSS_REGION=oss-cn-shanghai
OSS_PREFIX=media
OSS_ENDPOINT=https://oss-cn-shanghai.aliyuncs.com   # optional, derived from region
OSS_PUBLIC_ENDPOINT=https://test-cncms.oss-cn-shanghai.aliyuncs.com  # public URL base
OSS_CLIENT_UPLOADS=false      # direct browser-to-OSS uploads
OSS_ACL=public-read            # ACL applied to every upload (default: public-read)
```

- `OSS_ENDPOINT`: explicit upload endpoint. Derived from `OSS_REGION` if omitted.
- `OSS_PUBLIC_ENDPOINT`: public URL base used in stored document URLs. Use a
  bucket-hosted public endpoint or custom domain, not the internal upload
  endpoint.
- `OSS_CLIENT_UPLOADS=true`: signs a V4 PUT URL with `x-oss-object-acl` and the
  browser uploads directly. Bypasses server upload size limits. When enabled,
  add the app's domain to the bucket's CORS rules at `Bucket > 数据安全 > 跨域设置`,
  allow all methods, and allow `*` in `允许 Headers`.
- `OSS_ACL`: the plugin sets `x-oss-object-acl` on every PUT (server and signed
  client uploads). Credentials used must be allowed to set object ACLs.

#### Authentication

The plugin auto-detects credentials via `@alicloud/credentials`'s default
provider chain. Configure exactly one of the following:

**Local development — static AK/SK:**

```bash
ALIBABA_CLOUD_ACCESS_KEY_ID=your-access-key-id
ALIBABA_CLOUD_ACCESS_KEY_SECRET=your-access-key-secret
```

Legacy `OSS_ACCESS_KEY` / `OSS_ACCESS_SECRET` are auto-mapped onto these names
for back-compat — existing local `.env` files keep working.

**Production (ACK with RRSA):**

```bash
ALIBABA_CLOUD_ROLE_ARN=acs:ram::<uid>:role/<role-name>
ALIBABA_CLOUD_OIDC_PROVIDER_ARN=acs:ram::<uid>:oidc-provider/<provider-name>
ALIBABA_CLOUD_OIDC_TOKEN_FILE=/var/run/secrets/ack.alibabacloud.com/rrsa-tokens/token
```

The ACK pod-identity webhook injects these automatically when the
ServiceAccount is annotated for RRSA. The plugin defaults
`ALIBABA_CLOUD_OIDC_TOKEN_FILE` to the standard ACK path when omitted, so in
practice only `ALIBABA_CLOUD_ROLE_ARN` + `ALIBABA_CLOUD_OIDC_PROVIDER_ARN` are
strictly required.

Other Aliyun credential sources (ECS instance metadata, CLI profile,
credentials URI) are also picked up automatically — see
<https://github.com/aliyun/credentials-nodejs> for the full list.

## Code Editor

Any code editor is welcomed to work on the project, VS Code is recommended for a few reasons:

1. spell check dictionary is stored in .vscode settings JSON.
2. recommended extensions for prettier, eslint and others are provided in vscode settings.
