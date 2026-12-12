# Worklog: Marriott Dockerfiles Migration to Artifactory Base Image

**Date:** 2025-02-11
**Task:** Create slim and fat Dockerfiles using Marriott's internal base image

---

## Problem

Needed to create production Dockerfiles using Marriott's internal base image: `artifactory.marriott.com/icd/icd-baseimages-node:22.22.0-bookworm-slim`

---

## Challenges & Solutions

### 1. Non-Root User

**Problem**: Marriott base image runs as `marriott` user (uid 10000), not root. Commands to create users (`addgroup`/`adduser`) and `corepack enable pnpm` failed with permission errors.

**Solution**:

- Removed user creation commands entirely
- Used existing `marriott:marriott` user throughout
- Temporarily switch to `USER root` in deps and builder stages to run `corepack enable pnpm`, then switch back to `USER marriott`

### 2. Corporate TLS Certificates

**Problem**: Build failed with `SELF_SIGNED_CERT_IN_CHAIN` error when corepack tried to download pnpm from npm registry.

**Solution**: Set `NODE_EXTRA_CA_CERTS=/etc/ssl/certs/ca-certificates.crt` environment variable to use system CA store where corporate certificates are already installed. Applied to all stages (deps, builder, runner).

---

## Two Dockerfile Variants

### Dockerfile-marriott-slim (Slim)

**Purpose**: Production runtime image with minimal dependencies

**Characteristics**:

- Uses Next.js standalone mode
- Only includes 6 runtime packages (graphql, next, react, react-dom, sharp, typescript)
- Cannot run Payload CLI commands
- Optimized for size and security
- Default CMD: `node server.js`

### Dockerfile-marriott-fat (Fat)

**Purpose**: Admin/tools image with production dependencies

**Characteristics**:

- Includes all source files and production node_modules only (432 packages)
- Can run Payload CLI commands (migrate, generate:types, etc.)
- Does NOT include dev dependencies (saves ~140MB)
- Larger image size (1.27GB vs 483MB for slim)
- Compressed size: 248MB vs 120MB for slim
- Default CMD: `pnpm start` (production server)

**Usage**:

```bash
# Build
docker build -f Dockerfile-marriott-fat -t cncms:fat .

# Run production server (default)
docker run --rm -p 3000:3000 -e DATABASE_URL="..." cncms:fat

# Run migrations
docker run --rm -e DATABASE_URL="..." cncms:fat pnpm payload migrate

# Generate types
docker run --rm cncms:fat pnpm generate:types

# Run dev server
docker run --rm -p 3000:3000 -e DATABASE_URL="..." cncms:fat pnpm dev

# Interactive shell for admin tasks
docker run --rm -it cncms:fat bash
```

---

## Image Size Comparison

| Image    | Packages            | Size (Uncompressed) | Size (Compressed) | Use Case                 |
| -------- | ------------------- | ------------------- | ----------------- | ------------------------ |
| **slim** | 6 runtime only      | 483MB               | 120MB             | Production runtime       |
| **fat**  | 432 production deps | 1.27GB              | 248MB             | Admin tasks, Payload CLI |

**Key metrics**:

- Fat image is 2.6x larger than slim
- Fat saves ~140MB by excluding dev dependencies (432 vs 832 packages)
- Both use same Marriott base image with CA certificates
