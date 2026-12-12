# RBAC Design

## Permission Model

Three-level architecture:

```
┌──────────────────────────────────────────────────────────────────────┐
│  Level 1 — Permission (hardcoded)                                    │
│  Each collection × action × scope is a discrete permission key       │
│  e.g. page-layouts:create, page-layouts:read:own, media:read         │
├──────────────────────────────────────────────────────────────────────┤
│  Level 2 — Role (permission grid)                                    │
│  Each role is a named set of permission keys                         │
│  e.g. Editor = {page-layouts:create, page-layouts:read, …}           │
├──────────────────────────────────────────────────────────────────────┤
│  Level 3 — User (user management)                                    │
│  Each user is assigned one or more roles                             │
│  e.g. Alice = [Editor, Reviewer]                                     │
└──────────────────────────────────────────────────────────────────────┘
```

### Permission Key Format

Permission keys follow the pattern `collection:action[:scope]`:

```
collection:action          — unscoped (applies to all documents)
collection:action:scope    — scoped (applies only when scope condition is met)
```

**Scope** encodes stable, structurally meaningful conditions into the key
itself. This makes the permission grid self-documenting — an admin reading the
grid knows exactly what each permission grants without reading code.

| Scope | Meaning | Runtime enforcement |
|-------|---------|---------------------|
| `:own` | Documents created by the current user (`createdBy = req.user.id`) | Query constraint on `createdBy` field |
| `:own-editable-draft` | Own documents with `_status: draft` and not submitted for review | Query constraint on `createdBy` + `_status` + workflow state |
| `:editable-draft` | All documents with `_status: draft` and not submitted for review (any author) | Query constraint on `_status` + workflow state (no `createdBy` restriction) |
| `:own-record` | The user's own record (`id = req.user.id`). Used for the `users` collection where the user did not create the record but it represents them. | Query constraint on `id` field |
| `:workflow-in-review` | Documents currently in the review workflow | Query constraint on workflow state |
| `:workflow-approved` | Documents that have completed all review steps | Query constraint on workflow state |
| `:not-submitter-and-workflow-in-review` | In-review documents NOT submitted by the current user | Compound: `workflowStatus = inReview AND submittedBy != req.user.id` |
| `:not-submitter-and-workflow-approved` | Approved documents NOT submitted by the current user | Compound: `workflowStatus = approved AND submittedBy != req.user.id` |
| `:published` | Documents with `_status: published` | Query constraint on `_status` |
| (no scope) | All documents, no restriction | No additional constraint |

Scopes are **declarative shortcuts** — the system still evaluates the
corresponding query constraint at runtime, but the permission key determines
*which* constraint to apply.

### Permission Resolution (Active Role)

Users can hold multiple roles but only **one role is active at a time**. The
user selects their active role via a dropdown in the admin panel. The system
resolves only the active role's permission keys for access checks:

```
User roles: [Editor, Reviewer]
Active role: Editor
  → Resolved keys: {page-layouts:create, page-layouts:read, media:create, …}

User switches active role to: Reviewer
  → Resolved keys: {page-layouts:read:workflow-in-review, page-layouts:approve, …}
```

The active role selection is stored in `payload-preferences` and persists across
page navigations. Switching roles takes effect immediately — no re-login
required. The admin panel UI reflects the active role's capabilities (nav items,
available actions, visible collections).

### Access Control Architecture

Every action is controlled by **permission key matching** with scope constraints,
plus a **publish permission defense-in-depth hook**:

```
Request → [Permission Key + Scope Constraint] → Allowed
              │
              │ Does the active role have a matching
              │ collection:action[:scope] key?
              │ If scoped, apply the corresponding
              │ Payload Where constraint.
              │
              └─ No → Denied
```

1. **Permission key matching:** Checks for a matching `collection:action`
   or `collection:action:scope` key in the active role's permission set. If a
   scoped key is found, its corresponding query constraint is applied to
   filter results. Self-action guards (e.g., "cannot approve own submission")
   are encoded as compound scopes like `not-submitter-and-workflow-in-review`,
   making the guard structurally visible in the permission key itself.
2. **Publish permission defense-in-depth:** A `beforeChange` hook verifies the
   user has a publish key before allowing `_status → published`, guarding
   against cases where Payload's access layer might be bypassed (e.g.,
   `overrideAccess: true`).
3. **Recall endpoint:** The recall action is handled by a dedicated endpoint
   (`POST /api/reviews/recall`) that performs its own permission check and
   submitter identity verification inline — no separate hook needed.

| Permission key + scope (primary enforcement) | Endpoint / hook checks |
|---|---|
| Ownership (`createdBy = user`) | Publish permission verification (defense-in-depth) |
| Document lifecycle stage (`_status`) | Recall: `workflowStatus = inReview` + submitter identity |
| Workflow assignment (`in-review`, `approved`) | |
| Self-action guards (`submittedBy != user` via compound scopes) | |
| CRUD capability | |

### Action-to-Operation Mapping

Payload CMS exposes four access control operations: `create`, `read`, `update`,
and `delete`. Workflow actions like `publish`, `submit`, and `recall`
do not have dedicated Payload operations — they are all resolved under the
`update` operation (since they modify the document or its workflow state).
Note that `approve` and `request-changes` operate on the **Reviews** collection
(via custom endpoints), not on the content document itself, so they do NOT
require `update` access on the content collection.

Each collection's access config declares an array of permission keys per
operation. For example, a content page's `update` operation might include:

```
update: [keys.updateOwnEditableDraft, keys.updateEditableDraft, keys.updatePublished, keys.publish, keys.publishAny]
```

Workflow actions like `publish` and `approve` carry **explicit scope suffixes**
that encode both the required workflow state and (optionally) a self-action
guard. For example:

| Permission key | Scope constraint | Used in |
|---|---|---|
| `page-layouts:approve:not-submitter-and-workflow-in-review` | `workflowStatus = inReview AND submittedBy != user` (self-guard ON) | Reviews endpoint only |
| `page-layouts:approve:workflow-in-review` | `workflowStatus = inReview` (no self-guard) | Reviews endpoint only |
| `page-layouts:publish:not-submitter-and-workflow-approved` | `workflowStatus = approved AND submittedBy != user` (self-guard ON) | Content `update` access |
| `page-layouts:publish:workflow-approved` | `workflowStatus = approved` (no self-guard) | Content `update` access |

> **Note:** `approve` keys are NOT included in the content document's `update`
> access array — approval operates exclusively through the Reviews collection
> endpoints. Including them in `update` would grant reviewers edit access to
> content fields, which is not intended.

Both key variants exist in the permission catalog. The default seeder assigns
self-guarded keys to Reviewer and non-guarded keys to Publisher (see Default
Role Assignments). In Phase 2 (permission grid), an admin can swap keys per
role to toggle the guard on/off without any system-settings toggle.

### Admin Bypass

Admin users are identified by the `isAdmin` flag on the user record — not by
having every permission assigned via roles. When `isAdmin` is `true`, both
gates are bypassed entirely. This avoids the maintenance burden of keeping an
Admin role's permission set in sync as new collections are added.

---

## Roles

Five default roles seeded by migration (Editor, Reviewer, Publisher, Viewer +
Admin via `isAdmin` flag). Custom roles can be created by admins via the
permission grid (Phase 2).

| Role | Purpose |
|------|---------|
| **Admin** | Full access to every resource. Identified by `isAdmin` flag, not by role assignment. Bypasses both gates entirely. |
| **Editor** | Content creator. Creates and edits drafts. Submits content for review. Can recall submissions. Cannot delete documents. |
| **Reviewer** | Reviews content submitted through the publication workflow. Approves or requests changes on review steps. |
| **Publisher** | Final gatekeeper. Publishes content that has completed all review steps. |
| **Viewer** | Minimal-access role auto-assigned to new SSO users. Can only view the user list and update own profile. Users with this role see a dashboard banner prompting them to contact an admin for a proper role assignment. |

### Multi-Role Assignment and Role Switching

Users can hold **multiple roles** but operate under **one active role at a
time**. A role-switcher dropdown in the admin panel header allows the user to
change their active role without logging out.

**Behavior:**

- At login, the system defaults to the user's first assigned role (or the last
  active role stored in preferences).
- Switching roles immediately changes the resolved permission set and refreshes
  the admin panel to show only what the active role can access.
- The active role is stored in `payload-preferences` (per-user, persistent).
- Every request includes the active role in `req.user.activeRole`, which the
  access control system uses for permission resolution.

**Why role switching instead of merged permissions:**

- Enforces clear separation of duties at the UI level — a user must
  consciously switch to Reviewer mode before reviewing content.
- Simplifies access control logic — each request evaluates against exactly one
  role's permission set, not a union.
- Produces unambiguous audit trails — each action is recorded with the specific
  active role, not just a matched permission from an opaque merged set.
- Prevents accidental self-approval — the user sees only the UI affordances for
  their active role (e.g., no "Approve" button when acting as Editor).

### Role Hierarchy (Admin Only)

Admin is **not** a regular role in the permission grid. It is a special flag
(`isAdmin`) on the user record that bypasses both access-control gates. This
avoids the need to maintain a role definition containing every permission and
keeps Admin access immune to permission grid misconfiguration.

Editor, Reviewer, and Publisher are peer roles with no inheritance relationship
between them. Custom roles created by admins are also peers — they derive their
capabilities solely from the permissions assigned in the grid.

---

## Workflow Integrity Guards

Role switching provides structural separation of duties — a user must
explicitly switch to a different role to perform a different workflow stage.
However, switching roles alone does not prevent a determined user from
self-approving their own content. The following **identity-based guards**
provide defense-in-depth at the backend level.

### Self-Action Guards (Scope Constraints)

Self-action guards prevent users from approving or publishing their own
submissions. They are enforced at the **scope constraint** level via
compound scopes that encode both the workflow state condition and the
`submittedBy != user` check:

| Guard | Compound scope | Effect |
|-------|---------------|--------|
| **Self-review** | `not-submitter-and-workflow-in-review` | Reviewer cannot see/update documents they submitted — the document is filtered from query results |
| **Self-publish** | `not-submitter-and-workflow-approved` | Publisher cannot see/update documents they submitted — the document is filtered from query results |

**Implementation:** Payload `Where` query constraints applied by scope
resolution. When a user has `approve:not-submitter-and-workflow-in-review`, the
access function returns `{ and: [{ workflowStatus: { equals: 'inReview' } },
{ submittedBy: { not_equals: req.user.id } }] }`. Documents submitted by the
current user simply don't appear in the result set — silent filtering.

**No system-settings toggle needed.** Both guarded and non-guarded key variants
exist in the permission catalog:

| Key | Guard | Default assignment |
|-----|-------|-------------------|
| `approve:not-submitter-and-workflow-in-review` | Self-guard ON | Reviewer |
| `approve:workflow-in-review` | Self-guard OFF | (available for custom roles) |
| `publish:not-submitter-and-workflow-approved` | Self-guard ON | (available for custom roles) |
| `publish:workflow-approved` | Self-guard OFF | Publisher |

In Phase 2 (permission grid), an admin can swap keys per role to enable or
disable the self-guard — it's purely a matter of which key is assigned.

**Why Publisher defaults to no self-guard:** Publishers are a trusted role and
the content has already passed reviewer approval. Requiring a different person
to press "publish" after approval adds friction without meaningful security
benefit in most teams.

Admin users (`isAdmin: true`) bypass all scope constraints regardless of key.

### Audit Trail

Every action records the **user ID**, the **active role**, and the **matched
permission key** (e.g., `page-layouts:publish:workflow-approved`) in the audit log. Because only
one role is active at a time, the audit trail unambiguously shows which role the
user was acting as when they performed each action.

---

## Collection Categories

| Category | Collections | Versions/Drafts | Publication Workflow |
|----------|------------|-----------------|---------------------|
| **Content Pages** | `page-layouts`, `marketing-pages`, `loyalty-pages`, `more-choices-pages`, `campaign-pages`, `legal-pages` | ✅ | ✅ |
| **Content Pages (no workflow)** | `json-pages` | ❌ | ❌ |
| **Tools** | `sandbox-pages` | ✅ (no schedulePublish) | ❌ |
| **Media** | `media` | ❌ | ❌ |
| **Audiences** | `audiences` | ❌ | ❌ (same CRUD as content pages) |
| **Audience Parameters** | `audience-parameters` | ❌ | ❌ (read for all roles; create/update admin-only) |
| **API Keys** | `api-keys` | ❌ | ❌ (full CRUD for Reviewer + Admin; manages preview draft access keys) |
| **Users** | `users` | ❌ | ❌ |
| **RBAC** | `rbac-permissions`, `rbac-roles` | ❌ | ❌ (readable by all authenticated users; hidden from nav for non-admins; write is admin-only) |
| **Audit** | `audit-logs` | ❌ | ❌ (read in permission grid, writes system-only) |
| **System** | `payload-jobs`, `payload-kv`, `payload-locked-documents`, `payload-migrations`, `payload-preferences` | — | ❌ (excluded from permission grid) |

---

## Permission Keys (Full Catalog)

All permission keys in the system. These are hardcoded — the set of available
keys is defined in code and cannot be changed by admins. Admins control which
keys are assigned to which roles (Phase 2: via the permission grid UI).

### Content Page Collections

Applies to: `page-layouts`, `marketing-pages`, `loyalty-pages`,
`more-choices-pages`, `campaign-pages`, `legal-pages`. Shown with `page-layouts` as example;
other content page collections follow the same pattern.

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `page-layouts:create` | Create new draft documents | — |
| `page-layouts:read` | Read all documents (any workflow state, any author) | — |
| `page-layouts:read:own` | Read own documents (any workflow state) | `createdBy = req.user.id` |
| `page-layouts:read:workflow-in-review` | Read documents assigned for review | Workflow review entry exists for user |
| `page-layouts:read:workflow-approved` | Read workflow-complete drafts | Workflow state = approved |
| `page-layouts:read:published` | Read published documents | `_status = published` |
| `page-layouts:update:own-editable-draft` | Update own drafts not in review | `createdBy = req.user.id` + `_status = draft` + not submitted |
| `page-layouts:update:editable-draft` | Update any draft not in review (any author) | `_status = draft` + not submitted (no `createdBy` restriction) |
| `page-layouts:update:published` | Start new draft on published doc | `_status = published` (creates new draft version) |
| `page-layouts:delete:own-editable-draft` | Delete own drafts not in review | `createdBy = req.user.id` + `_status = draft` + not submitted |
| `page-layouts:delete:editable-draft` | Delete any draft not in review (any author) | `_status = draft` + not submitted (no `createdBy` restriction) |
| `page-layouts:submit` | Submit draft for review | Endpoint: own draft only |
| `page-layouts:recall` | Recall submission from review | Endpoint: `workflowStatus = inReview` + submitter identity |
| `page-layouts:approve:not-submitter-and-workflow-in-review` | Approve/request changes (self-guard ON) | Endpoint-only (Reviews collection) — NOT in content `update` access |
| `page-layouts:approve:workflow-in-review` | Approve/request changes (no self-guard) | Endpoint-only (Reviews collection) — NOT in content `update` access |
| `page-layouts:publish:not-submitter-and-workflow-approved` | Publish approved content (self-guard ON) | `workflowStatus = approved AND submittedBy != user` |
| `page-layouts:publish:workflow-approved` | Publish approved content (no self-guard) | `workflowStatus = approved` |
| `page-layouts:unpublish` | Unpublish live content (emergency) | Admin-only (`isAdmin` gate, not in permission grid) |

### Sandbox Pages

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `sandbox-pages:create` | Create sandbox page | — |
| `sandbox-pages:read:own` | Read own sandbox pages | `createdBy = req.user.id` |
| `sandbox-pages:update:own` | Update own sandbox pages | `createdBy = req.user.id` |
| `sandbox-pages:delete:own` | Delete own sandbox pages | `createdBy = req.user.id` |

### JSON Pages

No workflow, no drafts — simple unscoped CRUD.

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `json-pages:create` | Create new JSON page | — |
| `json-pages:read` | Read all JSON pages | — |
| `json-pages:update` | Update any JSON page | — |
| `json-pages:delete` | Delete any JSON page | — |

### Media

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `media:create` | Upload media | — |
| `media:read` | Read all media | — |
| `media:update` | Update media metadata | — |

> Media delete is admin-only (not in permission grid). Public read for
> subgraph/frontend uses `overrideAccess: true`.

### Audiences

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `audiences:create` | Create audiences | — |
| `audiences:read` | Read all audiences | — |
| `audiences:update` | Update audiences (including `activeInd` toggle) | — |

> Delete is not permitted via the permission grid. Deactivation is an update.

### Audience Parameters

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `audience-parameters:create` | Create audience parameters (admin-only) | — |
| `audience-parameters:read` | Read all audience parameters | — |
| `audience-parameters:update` | Update audience parameters (admin-only) | — |

> Delete is not permitted via the permission grid. Create and update are
> restricted to admin users — non-admin roles only receive `read`.

### API Keys

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `api-keys:create` | Create new API keys | — |
| `api-keys:read` | Read API key records (including key value) | — |
| `api-keys:update` | Update API key metadata (name, active, expiresAt) | — |
| `api-keys:delete` | Delete API keys | — |

> API keys manage preview draft access for the subgraph. Full CRUD granted to
> Reviewer and Admin. Keys are auto-generated on creation. Usage is tracked via
> `lastUsedAt` and audit logs.

### Users

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `users:read` | Read all user records (limited fields) | Field-level access hides sensitive fields |
| `users:update:own-record` | Update own user record | `id = req.user.id` |

> User create/delete is admin-only. Role/isAdmin fields are admin-only via
> field-level access.

### RBAC Collections

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `rbac-permissions:create` | Create permission entries | — |
| `rbac-permissions:read` | Read permission definitions | — |
| `rbac-permissions:update` | Update permission entries | — |
| `rbac-permissions:delete` | Delete permission entries | — |
| `rbac-roles:create` | Create roles | — |
| `rbac-roles:read` | Read role definitions | — |
| `rbac-roles:update` | Update roles (permission assignments) | — |
| `rbac-roles:delete` | Delete roles | — |

> RBAC collections are **readable by any authenticated user** (needed for the
> role switcher and profile display) but **hidden from admin navigation** for
> non-admin users. Write operations (create/update/delete) remain admin-only.
> In Phase 2, admins can grant write access to custom roles (e.g., a "DevOps"
> role that can modify role definitions).

### Admin Tools

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `component-catalog:read` | Access to the Component Catalog admin view | — |

> Controls visibility of the Component Catalog nav link and view. Assigned to
> Editor by default. Admin users bypass this check via `isAdmin`.

### Audit Logs

| Permission Key | Description | Scope enforcement |
|---|---|---|
| `audit-logs:read` | Read audit log entries | — |

> Write operations (create/update/delete) are **not** permission-gated — they
> are system-managed and immutable. No role, including Admin via the UI, can
> modify audit entries. Default: `audit-logs:read` assigned to Admin only but
> can be granted to other roles (e.g., DevOps, Compliance Auditor) via the
> permission grid.

### System Collections

`payload-jobs`, `payload-kv`, `payload-locked-documents`, `payload-migrations`,
`payload-preferences` — excluded from the permission grid. They retain Payload's
default access (authenticated users only) and are not visible in the admin panel
to non-admin users. These are Payload infrastructure internals, not business
data.

---

## Default Role Assignments

The five default roles are seeded with the following permission keys:

### Editor

```
page-layouts:create
page-layouts:read                      (all documents — drafts from all editors, published, in-review)
page-layouts:read:workflow-in-review   (own submissions only — can check status)
page-layouts:update:editable-draft     (all drafts not in review, any author)
page-layouts:update:published
page-layouts:submit
page-layouts:recall
(same pattern for all content page collections)
json-pages:create
json-pages:read
json-pages:update
json-pages:delete
media:create
media:read
media:update
audiences:create
audiences:read
audiences:update
audience-parameters:read
sandbox-pages:create
sandbox-pages:read:own
sandbox-pages:update:own
sandbox-pages:delete:own
users:read
users:update:own-record
component-catalog:read
```

> **Design note:** Editors intentionally have no `delete` permission on content
> page collections. Deletion is reserved for Admin users. Editors can only
> delete their own sandbox pages (`sandbox-pages:delete:own`).

### Reviewer

```
page-layouts:read:workflow-in-review
page-layouts:read:workflow-approved
page-layouts:read:published
page-layouts:approve:not-submitter-and-workflow-in-review   (self-guard ON — cannot approve own submissions)
(same pattern for all content page collections)
json-pages:read
media:read
audiences:read
audience-parameters:read
api-keys:create
api-keys:read
api-keys:update
api-keys:delete
sandbox-pages:create
sandbox-pages:read:own
sandbox-pages:update:own
sandbox-pages:delete:own
users:read
users:update:own-record
```

> **Design note:** The reviewer's `approve` key grants permission to
> approve/request changes via the Reviews collection endpoints. It does NOT
> appear in the content document's `update` access array — reviewers have
> read-only access to content documents. This prevents reviewers from
> accidentally editing content fields while reviewing.

### Publisher

```
page-layouts:read:workflow-approved
page-layouts:read:published
page-layouts:publish:workflow-approved   (self-guard OFF — publisher can publish own submissions)
(same pattern for all content page collections)
json-pages:read
media:read
audiences:read
audience-parameters:read
sandbox-pages:create
sandbox-pages:read:own
sandbox-pages:update:own
sandbox-pages:delete:own
users:read
users:update:own-record
```

### Viewer

```
users:read
users:update:own-record
```

> Minimal-access role auto-assigned to new SSO users. Dashboard banner prompts
> the user to contact an admin for a proper role.

### Admin

Admin bypasses the permission grid via `isAdmin` flag. For reference, the
following keys exist but are only meaningful if assigned to non-admin custom
roles in Phase 2:

```
rbac-permissions:create
rbac-permissions:read
rbac-permissions:update
rbac-permissions:delete
rbac-roles:create
rbac-roles:read
rbac-roles:update
rbac-roles:delete
audit-logs:read
```

---

## Content Page Collections

These collections use Payload's built-in `versions.drafts` and the
`@payloadcms/plugin-publication-workflows` plugin. The document lifecycle is:

```
                          recall ¹
                 ┌──────────────────────────┐
                 │                          ▼
  ┌─────────┐   │  submit     ┌───────────┐   all steps    ┌──────────┐   publish   ┌───────────┐
  │  Draft   │──┘───────────► │ In Review  │ ─────────────► │ Approved │ ──────────► │ Published │
  └─────────┘     (editor)    └───────────┘   approved      └──────────┘ (publisher) └───────────┘
       ▲                           │                                                      │
       │                           │ request                                              │
       └───────────────────────────┘ changes                           unpublish ²        │
                                     (reviewer)                       (admin only)        │
                                                               ◄─────────────────────────┘

  After publish, editor can start a new draft version on the same document →
  the published version stays live until the new draft completes the workflow.
```

¹ **Recall:** Editor withdraws submission before any review step is approved.
² **Unpublish:** Emergency action, admin-only.

---

## Implementation Phases

### Phase 1 — Core RBAC (Current Scope)

Hardcoded roles and permissions. No admin UI for permission configuration.

**Deliverables:**

1. **Permission key registry** — All permission keys defined in code as a
   constant map. The full catalog (above) is the source of truth.
2. **Viewer role and SSO default** — New SSO users are auto-assigned the
   Viewer role (minimal access: read users + update own profile). A dashboard
   banner prompts them to request a proper role from their admin.
3. **Five default roles** — Editor, Reviewer, Publisher, Viewer, Admin. Each
   role's permission key set is hardcoded in a seed migration.
4. **Role switching** — Dropdown in admin panel header. Active role stored in
   `payload-preferences`. Access functions read `req.user.activeRole`.
5. **Permission key enforcement** — Access control functions check the active
   role's permission keys. Scoped keys apply their corresponding query
   constraints. Self-action guards are encoded as compound scopes (e.g.,
   `not-submitter-and-workflow-in-review`) and enforced at the query level.
6. **Publish defense-in-depth hook** — `beforeChange` hook verifies publish
   permission as belt-and-suspenders check.
7. **Recall endpoint** — Dedicated endpoint with inline permission check,
   submitter identity verification, and workflow state reset.
8. **Audit logging** — All actions log user ID, active role, and matched
   permission key.
9. **Admin bypass** — `isAdmin` flag bypasses permission checks and scope
   constraints.

**What is NOT in Phase 1:**

- No admin UI for creating custom roles.
- No admin UI for editing permission grids (role ↔ permission assignment).
- No per-collection or per-document permission overrides.

### Phase 2 — Admin Permission UI (Future)

Admin interface for managing roles and permissions at runtime.

**Deliverables:**

1. **Permission grid UI** — Admin page showing a matrix of roles × permission
   keys. Admins can toggle permissions on/off for each role. The set of
   available keys remains hardcoded (Phase 1); only the assignment is
   configurable. Self-action guards are managed naturally through the grid by
   swapping between guarded and non-guarded key variants (e.g.,
   `approve:not-submitter-and-workflow-in-review` ↔
   `approve:workflow-in-review`).
2. **Custom role management** — Admin can create, rename, and delete custom
   roles. Default roles (Editor, Reviewer, Publisher) cannot be deleted but
   can have their permissions modified.
3. **Role assignment UI** — User management page allows assigning multiple
   roles to a user.
4. **Validation warnings** — When a custom role combines permissions that
   span workflow stages (e.g., `submit` + `approve`), show a non-blocking
   warning: *"This role grants both submit and approve. Self-action guards
   will prevent the same user from approving their own submissions (when
   the guarded key variant is assigned)."*

### Phase 3 — Advanced (Future, TBD)

Potential future enhancements (not planned, listed for awareness):

- Per-collection permission overrides (e.g., stricter rules for `campaign-pages`
  than other content pages).
- Delegation — allowing a Publisher to temporarily delegate publish rights to
  another user for a specific document.
- Time-based permissions (e.g., publish window restrictions).
- Integration with external identity providers for role mapping (SSO → RBAC
  role sync).
