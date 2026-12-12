---
name: seed-content
description: 'Seed CMS content from designs, screenshots, or specifications into Payload collections. Analyzes designs to extract content, uploads media, creates documents in dependency order. Use when asked to: create/seed/push/populate content, seed from a design or screenshot, create test data for collections, bulk content creation.'
user-invocable: true
---

# Seed Content

## Keywords

seed content, create content, push content, populate CMS, upload media, seed from design, screenshot to content, bulk create, initial data, test data, content seeding, push data, add content, create pages, seed pages

## Overview

Analyze visual designs, screenshots, or text specifications to extract content, then seed it into Payload CMS collections using the `scripts/content.ts` CLI tool. The tool works with any collection — no modifications needed when new collections are added.

**Use this skill when:** The user asks to create, seed, push, or populate content from a design, screenshot, specification, or description.

**Prerequisite:** The dev server must have been run at least once (`pnpm dev`) to push the latest schema to the database.

---

## Workflow

Follow these steps in order:

### Step 1: Health Check

Before doing anything else, run a simple read-only query to verify the database is accessible and the schema is in sync:

Write `/tmp/health-check.json`:

```json
{ "collection": "users", "limit": 1 }
```

Then run:

```bash
pnpm content list /tmp/health-check.json
```

If this fails with a schema error or timeout, follow the "DB Schema Out of Sync" troubleshooting section. **Do NOT continue until this check passes.**

---

### Step 2: Analyze the Source

Read the screenshot, design file, or specification. Identify all content elements:

- **Text content**: titles, descriptions, body copy, CTAs, overlines, subtitles
- **Images needed**: backgrounds, icons, banners, card images
- **Block structure**: which block type (`blockType`) each UI element maps to
- **Collections involved**: which Payload collections will hold the content
- **Locale**: Chinese content → `zh` (default), English → `en`

**Tip:** Read `src/generated/payload-types.ts` to check the exact field names and types for each collection and block.

---

### Step 3: Map Content to Collections & Blocks

Produce a structured content map. For each visual element in the design, map it to a collection, block type, and fields. The table below is an **example** — your actual map will vary based on the design:

| Visual Element      | Collection | Block Type                      | Key Fields                                                      |
| ------------------- | ---------- | ------------------------------- | --------------------------------------------------------------- |
| Hero banner         | campaign   | `banner`                        | title, body, image, cta                                         |
| Navigation tabs     | loyalty    | `pageNavigation`                | items (campaignPageNavigationItem, marketingPageNavigationItem) |
| Hotel section title | marketing  | `sectionHeader`                 | icon, title, body                                               |
| Hotel cards row     | marketing  | `cardList`                      | items (hotelCard with hotelCode)                                |
| Promo card          | marketing  | `promoteCard` (inside cardList) | tag, title, body, image, ctas                                   |

Adapt the map to match the actual design. Read the block definitions in `src/blocks/` or types in `src/generated/payload-types.ts` to find the right block type for each element.

Also note:

- Which images are needed and where they're reused
- Relationships between documents (e.g., loyalty page referencing campaign/marketing page IDs via pageNavigation)

---

### Step 4: Clarify Unknowns with User

**Do NOT proceed until all ambiguities are resolved.**

Before creating any content, present the content map and ask the user about anything unclear:

- Text that's hard to read or partially obscured in screenshots
- Which block type to use when multiple could fit
- Missing content: English translations, CTA target URLs, link destinations
- Whether to use placeholder images or if user will provide real image files
- Business logic: member tier styles, countdown end dates, hotel codes
- Channel target: APP, MP (Mini Program), or WEB
- Whether content should be published or draft

Use AskUserQuestion to present a structured list of questions. Wait for answers before proceeding.

---

### Step 5: Plan Dependency Order

Documents must be created in dependency order. Create in layers:

| Layer | What                             | Why                                                 |
| ----- | -------------------------------- | --------------------------------------------------- |
| 0     | Media uploads (images, icons)    | No dependencies                                     |
| 1     | Leaf pages (campaign, marketing) | Reference media IDs                                 |
| 2     | Parent pages (loyalty)           | Reference campaign/marketing IDs via pageNavigation |
| 3     | Top-level layouts (page-layouts) | Reference all above                                 |

Within each layer, order doesn't matter.

---

### Step 6: Prepare Media

For each image needed:

1. If the user provided image files → use their absolute paths
2. If no real images available → use `tests/helpers/fixtures/test-image.png` as placeholder
3. Upload via the `upload` command (see CLI Reference below)

Capture the output JSON — you'll need the `id` values for dependent documents.

---

### Step 7: Create Documents

Use the `batch` command for multi-document creation with dependency chaining (`$N.field` refs), or individual `create` commands for simple cases.

**Critical reminders:**

- Block arrays require `blockType` discriminator field
- **Always set `blockName`** on every block — this is the label shown in the admin panel. Without it, blocks display as "Untitled" which makes content hard to manage. Use a short, descriptive Chinese label (e.g., `"blockName": "FIFA世界杯横幅"` for a banner, `"blockName": "页面导航"` for page navigation).
- Relationship fields accept a numeric ID
- All document IDs are `number` type (not string)
- Localized fields use the `locale` option (default `zh`)
- **Slugs must be English**, lowercase, kebab-case, and unique per collection (e.g., `"slug": "loyalty-points"`, not `"slug": "乐享积分"`). The slug is a URL-safe identifier, not a display name.
- Fill in as many fields as possible from the design — don't leave optional fields empty if the design shows content for them. The goal is content that a content manager can immediately recognize and work with.

---

### Step 8: Verify

List created documents to confirm they exist. Write a query JSON file, then run:

```bash
pnpm content list /tmp/verify.json
```

Where `/tmp/verify.json` contains:

```json
{ "collection": "<slug>", "where": { "slug": { "equals": "<value>" } } }
```

---

## CLI Reference

All commands read input from a JSON file. Run via `pnpm content <command> <input.json>`.

Payload initialization has a 10-second timeout (adjustable via `CMS_INIT_TIMEOUT_MS` env var). If the dev DB schema is out of sync and triggers an interactive push prompt, the script will time out and suggest running `pnpm payload migrate:fresh` or `pnpm dev`.

### Writing input files

Write a JSON file (e.g., to `/tmp/`) with the command parameters, then pass its path:

```bash
pnpm content create /tmp/my-input.json
```

### `create` — Insert a new document

Input file:

```json
{
  "collection": "campaign",
  "locale": "zh",
  "data": { "title": "活动页面", "channel": "APP", "sections": [] }
}
```

Fields: `collection` (required), `data` (required), `locale` (default `"zh"`), `depth` (default `0`), `draft` (default `false`)

### `upload` — Create with file attachment

Input file:

```json
{
  "collection": "media",
  "file": "/absolute/path/to/image.png",
  "data": { "alt": "Banner image" }
}
```

Fields: `collection` (required), `file` (required, absolute or relative path), `data` (optional), `locale` (default `"zh"`)

### `list` — Paginated query

Input file:

```json
{
  "collection": "campaign",
  "where": { "slug": { "equals": "my-campaign" } },
  "limit": 10
}
```

Fields: `collection` (required), `where` (optional), `limit` (default `10`), `page` (default `1`), `sort` (optional), `locale`, `depth`

### `get` — Fetch by ID

Input file:

```json
{ "collection": "campaign", "id": 5, "depth": 2 }
```

### `update` — Patch by ID

Input file:

```json
{
  "collection": "campaign",
  "id": 5,
  "locale": "en",
  "data": { "title": "Campaign Page (EN)" }
}
```

### `delete` — Remove by ID

Input file:

```json
{ "collection": "campaign", "id": 5 }
```

### `batch` — Sequential operations with dependency chaining

Input file contains a JSON array. Each item has an `op` field plus the same fields as the corresponding command. Use `$N.field` to reference the Nth result's field (zero-indexed).

```json
[
  {
    "op": "upload",
    "collection": "media",
    "file": "tests/helpers/fixtures/test-image.png",
    "data": { "alt": "活动横幅" }
  },
  {
    "op": "create",
    "collection": "campaign",
    "data": {
      "title": "积分活动",
      "backgroundImage": "$0.id",
      "channel": "APP",
      "sections": [
        {
          "blockType": "campaignCard",
          "title": "赚取积分",
          "image": "$0.id"
        }
      ]
    }
  },
  {
    "op": "create",
    "collection": "loyalty",
    "data": {
      "title": "忠诚度主页",
      "channel": "APP",
      "sections": [
        {
          "blockType": "pageNavigation",
          "items": [{ "blockType": "campaignPageNavigationItem", "name": "活动", "page": "$1.id" }]
        }
      ]
    }
  }
]
```

---

## Output Format

All commands output JSON to stdout:

```json
{"ok": true, "result": { "id": 42, ... }}
```

On error (written to stderr):

```json
{ "ok": false, "error": "Error message" }
```

Batch returns `{"ok": true, "result": [...]}` — an array of results in operation order.

---

## Collection Schema Notes

- Read `src/generated/payload-types.ts` for exact field shapes per collection
- All IDs are `number` (not string)
- Relationship fields accept `number` (the referenced document's ID)
- Block arrays require a `blockType` string discriminator
- Draft-enabled collections: loyalty, campaign, marketing, page-layouts
- Locales: `"zh"` (default), `"en"`
- Common meta fields: `title`, `description`, `backgroundImage`, `channel`

---

## Common Block Types

| Block Slug          | Used In                      | Purpose                                             |
| ------------------- | ---------------------------- | --------------------------------------------------- |
| `carousel`          | loyalty, campaign, marketing | Carousel container (holds `banner` blocks)          |
| `banner`            | inside carousel              | Hero banner with image, title, body, CTA, countdown |
| `pageNavigation`    | loyalty                      | Tab navigation linking to campaign/marketing pages  |
| `sectionNavigation` | campaign, marketing          | Section-level nav with icons and anchors            |
| `sectionHeader`     | marketing                    | Section title with icon and body text               |
| `subSectionHeader`  | marketing                    | Sub-section heading with optional CTA               |
| `cardList`          | marketing                    | Container for card blocks                           |
| `optionList`        | marketing                    | Selectable options list                             |
| `bottomSheet`       | marketing                    | Modal/overlay content                               |
| `campaignCard`      | campaign                     | Promotional campaign card                           |
| `promoteCard`       | inside cardList              | Card with member tier styling                       |
| `hotelCard`         | inside cardList              | Hotel reference by code                             |
| `miniCard`          | inside cardList              | Compact card with icon                              |
| `verticalCard`      | inside cardList              | Vertical image-above-text card                      |
| `circularCard`      | inside cardList              | Circular image card                                 |
| `cobrandCard`       | inside cardList              | Co-brand partner card                               |

---

## Troubleshooting

| Error                              | Cause                                     | Fix                                                 |
| ---------------------------------- | ----------------------------------------- | --------------------------------------------------- |
| `Usage: pnpm content ...`          | Missing command or input file             | Provide both: `pnpm content create /tmp/input.json` |
| `ENOENT`                           | Input file or upload file not found       | Check the file path exists                          |
| Validation error                   | Missing required fields or wrong types    | Check `payload-types.ts` for required fields        |
| `Unknown batch op`                 | Invalid `op` in batch array               | Use: create, upload, update, delete                 |
| `media_locales does not exist`     | DB schema out of sync                     | See "DB Schema Out of Sync" below                   |
| `Payload initialization timed out` | Schema push waiting for interactive input | See "DB Schema Out of Sync" below                   |
| `Is ... enum created or renamed`   | Schema push needs interactive input       | See "DB Schema Out of Sync" below                   |

### DB Schema Out of Sync

If the content script fails with a schema error, interactive push prompt (e.g., "Is \_locales enum created or renamed from another enum?"), or a missing table/column error, the dev database is out of sync.

**MANDATORY: You MUST call the AskUserQuestion tool to present the options below. Do NOT present them as plain text. Do NOT pick an option yourself.**

AskUserQuestion options to present:

- **Option 1: "Run pnpm dev myself"** — Description: "Safest option, preserves existing data. Type `! pnpm dev` in the prompt, answer the schema questions, then Ctrl+C when done. Claude cannot run this because it requires interactive input."
- **Option 2: "Reset dev database"** — Description: "Run `pnpm payload migrate:fresh` — drops ALL tables and re-runs migrations. Destroys all existing data. Claude will run this for you."

If the user picks option 1, wait for them to finish and then retry the health check. If the user picks option 2, run it with auto-confirm: `echo y | pnpm payload migrate:fresh`, then retry the health check.

**Exception — pure timeout with no schema prompt:** If the error is `Payload initialization timed out` and the output does NOT contain any interactive prompt (no "Is ... enum created or renamed", no "Pulling schema from database"), the init is just slow. Do NOT ask the user — automatically retry with a higher timeout: `CMS_INIT_TIMEOUT_MS=30000 pnpm content ...`
