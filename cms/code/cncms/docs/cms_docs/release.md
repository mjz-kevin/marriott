---
last_modified: 2026-09-21
modified_by: Kun Ran
---

# Production releases

This workflow applies to cncms production releases, including patches. Ordinary
LLE deployments (`dev`, `test`, `stg`, `perf`) do not require it.

## Versioning

cncms has its own `MAJOR.MINOR.PATCH` version in `package.json`.

| Bump | Use for |
| --- | --- |
| Major | A major development batch, typically several months of feature improvements |
| Minor | Small features and change requests |
| Patch | Bug fixes |

The architect decides backward compatibility separately; it is not encoded in
the version number. DevOps owns image creation and naming.

## Prepare and iterate on a release

1. **ASK the user to choose Patch, Minor, or Major.** Show all three resulting
   version numbers, recommend one based on scope, and wait for the answer.
2. Create `release/<version>` from the agreed commit in an isolated worktree.
   Bump `package.json` before the first candidate build. Keep this version through
   testing and final tagging while development continues on `main`.
3. Develop and fix the candidate, following the normal repository checks.
4. Read remote tags and suggest the next `v<version>-build.<sequence>`, such as
   `v1.2.3-build.01`. Use one sequence per version across all LLEs: highest existing
   number plus one, starting at `01`. The user enters the suggested name when
   running the Harness CI/CD pipeline; Harness creates the deployment tag.
5. **ASK the user whether the candidate was tested and accepted.** Repeat
   development, deployment, and testing with new candidate tags as needed.

## Production release checklist

Start this checklist when the user says a release is ready for production.

### 1. Select the release and confirm testing

- [ ] If the user says “Let's release v<version>”, use that version. Otherwise,
  inspect remote release branches and tags and ask which unreleased version to
  release. If there is only one, ask the user to confirm it. A formal Git tag alone
  does not prove production deployment; ask the user if release status is unclear.
- [ ] Find the latest candidate tag for that version by build sequence and show
  its tag and commit. **ASK the user again whether this exact candidate is fully
  tested and accepted for production.** Wait for confirmation; otherwise return
  to candidate iteration.

### 2. Final verification and tagging

- [ ] Check out the confirmed candidate tag in an isolated worktree and verify
  its `package.json` version. Run `pnpm lint`, `pnpm lint:tsc`, and `pnpm test`
  locally as the final check. Follow [AGENTS.md](../../AGENTS.md) for environment
  setup and command logging; also run `pnpm migration:drift` for migration changes.
- [ ] Review integration with `main`, especially migrations. If fixes or a rebase
  change the candidate, deploy a new build and obtain testing confirmation again.
- [ ] After checks pass, create and push `v<version>` on the exact tested commit.
  Keep the candidate tag and verify both remote tags resolve to the same commit.
  Do not change `package.json` again or move an existing tag.
- [ ] Create a release PR from `release/<version>` into `main` for a **merge
  commit**. Keep the formal tag on the tested commit, not the later merge commit.
  In its description, list changes since the previous production release under
  Conventional Commit sections (`feat`, `fix`, `chore`, etc.), with short
  descriptions. Omit empty sections. Include a brief IDCN summary using the
  handoff table below; mark unknown details as pending and update them when confirmed.

Do not rebase `main` onto the release branch or automatically sync a frozen
candidate. If changes from `main` are required, rebase the release branch onto
`origin/main` and test a new candidate. Follow the migration rebase rules in
[AGENTS.md](../../AGENTS.md); involve the architect if migration histories diverge.

### 3. Release window and IDCN handoff

- [ ] Obtain the production release window from the PM: CHG number, approved date,
  start/end time, and timezone. If not already approved, ask the user to request it.
- [ ] Summarize changes from the previous production release, confirming that
  baseline with the user if needed. Include migration/configuration steps.
- [ ] Ask the user for existing image tags used in testing if not already known.
  Do not audit LLE deployment history; use the user's testing confirmation.
  DevOps creates and names the production image.
- [ ] Print this table for the user to prepare the IDCN ticket and update the
  release PR description with the same details. Mark missing information as
  pending; production deployment requires the approved window.

| Field | Details |
| --- | --- |
| Release / components | `v<version>`; `cncms`; `<other required services>` |
| CHG / window | `<CHG number>`; `<approved date, start–end, timezone>` |
| Source | `<tested commit SHA>`; `<release PR>` |
| Testing | `<accepted candidate tag>`; `<existing image tags used in testing>`; `<user confirmation>` |
| Changes | `<short summary, migration/configuration steps>` |
| Content Ops follow-up | `<required actions after deployment, or none>` |
| Deployment image | DevOps to confirm; source Git tag is `v<version>` |

### 4. Completion

- [ ] Confirm the production deployment outcome with the user/DevOps and any
  Content Ops follow-up.
- [ ] After the release PR is merged and production deployment is complete,
  delete the release branch; retain its tags.
