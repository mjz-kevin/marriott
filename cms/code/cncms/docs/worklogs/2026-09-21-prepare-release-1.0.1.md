# Prepare release 1.0.1

## Changes

- Created `release/1.0.1` from `909647faa19c427fdc115858ba80a2b412b6e99f` in an isolated worktree.
- Bumped `package.json` from `1.0.0` to `1.0.1`.
- Configured local database and Redis isolation for validation.

## Validation

- `pnpm lint`: passed with nine existing warnings and no errors.
- `pnpm lint:tsc`: passed.
- `pnpm test`: 96 unit tests and 263 integration tests passed.
- `pnpm migration:drift`: no drift.
- The first integration attempt could not connect to local Postgres. Started the local services, reran successfully, and stopped them afterward. The suite removed its temporary database.

## Next steps

- Suggested first Harness candidate tag: `v1.0.1-build.01`; no matching remote tags existed during preparation.
- Candidate deployment, testing acceptance, and production release remain pending. Harness creates the candidate tag.
