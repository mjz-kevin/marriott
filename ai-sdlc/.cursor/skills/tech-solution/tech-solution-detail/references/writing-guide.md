# Tech Solution Writing Guide

Shared by `tech-solution-prd`, `tech-solution-spike`, and `tech-solution-detail` (the PRD-level and Spike skills reference this file at `../tech-solution-detail/references/writing-guide.md`). It defines **how the text is laid out** so a reviewer can scan the solution instead of reading walls of prose. Diagrams are covered by the sibling [diagram-guide.md](diagram-guide.md); this guide covers everything else.

Goal: a TL / DEV finds the decision, the scope, and the risk of any section in a few seconds. Prefer the shape that matches the content (list, numbered steps, table, diagram) over a paragraph.

## 1. Principles

| Principle | Rule |
|-----------|------|
| Conclusion first | Every section and every field opens with its conclusion or a one-line summary; details follow as sub-items. A reader who stops after the first line still knows the answer |
| One idea per item | One bullet = one fact / decision / constraint. Never chain several facts with `;` or "and" in one bullet or one cell |
| Shape follows content | Pick the format by the content's shape (§2), not by habit. A paragraph is the last resort, for rationale that is truly narrative |
| Short, scannable units | Respect the length limits (§3); when content exceeds them, split it — don't compress it |
| Self-contained | Every ID, abbreviation, and reference resolves inside the document (§5) |
| Say it once | One fact lives in one place; other sections reference it (`see §3 Fallback Plan`, `R-03`) instead of restating it |
| Rendering-safe | Use only the Markdown the publish / PDF steps render (§6) |

## 2. Which format for which content

| Content shape | Format | Example |
|---------------|--------|---------|
| 3+ parallel items (capabilities, constraints, surfaces, dependencies) | `-` bullet list | In-scope surfaces, constraints |
| Steps in time order (≤ 6, single actor) | `1.` numbered list | Publish → fetch → prefetch → apply |
| Steps across several systems, branching, states, structure | Diagram per `diagram-guide.md` | Sequence / flowchart / state diagram |
| Items that each have 2+ attributes | Table, one row per item | Failure mode → fallback; field → meaning → type; flag → default → on read failure |
| Options × dimensions | Comparison matrix | Spike option comparison |
| A decision, verdict, or recommendation | Its own line with a bold label | `**Decision:** reuse the existing CDN` / `**Conclusion:** Triggered (conservative)` |
| A few labeled facts about one subject | Bold-label bullets, one per fact | `- **Timing:** cold start + return to foreground` |
| Rationale that is genuinely narrative | Short paragraph (≤ 3 sentences) | Why now |

A multi-part field becomes **"one-line summary + sub-items"**:

```markdown
- **Key Flow / Sequence**: Publish → fetch → prefetch → cache → activate → apply (Figure 2).
  - **Fetch timing:** every cold start and return-to-foreground, rate-limited.
  - **Activation:** next cold start or foreground after a window boundary; no mid-session switch.
  - **Completeness:** a theme is applied only when every asset is cached and hash-verified.
```

## 3. Length limits

Counted in English words (for Chinese text, roughly 2 characters ≈ 1 word). Code identifiers, links, and numbers count as one word each.

| Unit | Limit | When exceeded |
|------|-------|---------------|
| Paragraph | ≤ 3 sentences, ≈ 60 words | Turn it into a summary line + bullets, or a table |
| Bullet item | One sentence, ≈ 25 words (≈ 2 rendered lines) | Keep a short lead in the bullet and move details into nested sub-bullets |
| Nesting | ≤ 2 levels | Promote the deeper level to a table below the item |
| Table cell | ≈ 30 words, or ≤ 3 short lines separated by `<br>` | Write a summary + `see below` in the cell, then put the details **directly below the table, inside the same section**, as a list or a small table (labeled with the row name in bold, e.g. `**In Scope — App surfaces:**`) |
| Two-column `Item / Content` row covering several sub-areas | — | Split into several rows with a qualified label: `In Scope — CMS`, `In Scope — API`, `In Scope — App` |
| List length | ≈ 7 items per list | Group into labeled sub-lists, or move to a table |

These are targets for readability, not hard truncation: never drop a fact to meet a limit — restructure instead.

## 4. Sentence style

| Rule | Description |
|------|-------------|
| Short, active, concrete | `The app falls back to the default theme` — not `It is ensured that fallback to the default theme will be performed by the app` |
| Lead with the subject that acts | `CMS rejects overlapping windows` rather than `Overlapping windows are rejected by CMS validation` |
| No filler | Drop lead-ins such as "It should be noted that", "In order to", "As mentioned above", "Basically" |
| Numbers over adjectives | `≤ 50 ms P95` not `very fast`; `≤ 300 KB` not `small` |
| Identifiers in code | Code paths, classes, flags, fields, endpoints in backticks: `CNYHelper`, `MAR_CHINESE_NEW_YEAR_FEATURE` |
| Bold sparingly | Bold only the lead label of an item or a verdict (`**Triggered**`); at most one bold run per bullet, never whole sentences |
| Consistent terms | One name per concept across text, tables, and diagrams (don't alternate "Theme Manager" / "theme engine" / "skin module") |
| Uncertainty is explicit | Unverified or pending facts are tagged inline (`(to verify)`, `(pending R-01)`) and tracked as a risk / open item, not hidden in a long sentence |

## 5. IDs and references must resolve

| Rule | Description |
|------|-------------|
| No internal clarification IDs | Don't cite IDs from the clarification conversation (`Q2`, `A5`, `Q7`) — readers don't have that list. Write the content itself; if it is still open, track it as a risk / open item and cite that ID |
| IDs defined in the doc | `R-01`, `T-01`, `A-01`, `O-01`, `S1`, `Figure N` may be cited only when defined somewhere in the document |
| Abbreviations | Spell out a non-obvious abbreviation on first use: `Feature Flag (FF)`; widely known ones (API, CDN, CMS, P95) need no expansion |
| Cross-references | Point to the section or ID (`see §4 Dependencies`, `R-03`), not "above" / "below" across sections |

## 6. Rendering-safe Markdown

The publish step (`confluence-publish`) and the PDF step (`md-to-pdf`) both render the constructs below. Anything else may render as plain text.

| Use | Don't use |
|-----|-----------|
| `-` / `*` bullets and `1.` numbered lists, nested by indenting to the parent's text (2 spaces under `- `, 3 under `1. `) | `•`, `·`, `▪`, `→` as bullet characters (rendered as a plain paragraph) |
| Tables; inside a cell only inline text, `code`, **bold**, links, and `<br>` line breaks | Lists, code blocks, or tables inside a table cell |
| `**bold**`, `` `code` ``, `[text](url)` | Italic for emphasis, HTML tags other than `<br>` in cells |
| A one-paragraph `>` quote for a single key note | Multi-paragraph quotes; quotes used as panels for whole sections |
| Fenced ```` ```json ```` / ```` ```mermaid ```` blocks | Indented code blocks |

Leave a blank line before and after every list, table, and code block.

## 7. Placement inside the template

The structure rules of each skill ("Faithful to the template", "no new headings") still apply. Within an **existing** section or field, the following are that section's content and are allowed:

- Nested sub-bullets under a template bullet.
- A small table or list placed directly below a template table, labeled in bold with the row it expands (`**In Scope — App surfaces:**`).
- Splitting one template row into several rows with a qualified label (`In Scope — CMS` / `In Scope — App`), keeping the template's row order.
- A bold-label verdict line (`**Decision:** …`).

Not allowed: new headings, lead-in sentences that only introduce the next table, or commentary not tied to a template field.

## 8. Self-check (run before handoff)

- [ ] Every section / field opens with its conclusion or a one-line summary
- [ ] No paragraph over ≈ 60 words / 3 sentences; no bullet over ≈ 25 words; no table cell over ≈ 30 words or 3 `<br>` lines
- [ ] Multi-attribute content (failure → fallback, field → meaning, flag → default) is a table, not a sentence chain
- [ ] Sequences are numbered lists or diagrams, not prose
- [ ] No `•` / `·` pseudo-bullets; no list or table inside a table cell
- [ ] No internal clarification IDs (`Q2`, `A5`); every cited ID / figure is defined in the document
- [ ] Each fact is stated once; other mentions reference it
- [ ] Bold only on lead labels and verdicts
