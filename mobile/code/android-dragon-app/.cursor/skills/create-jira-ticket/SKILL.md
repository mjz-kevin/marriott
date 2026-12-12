---
name: create-jira-ticket
description: Create Jira tickets with required project fields and user approval. Use when the user wants to create a Jira ticket, Jira issue, Android ticket, iOS ticket, bug, task, story, or subtask.
---

# Create Jira Ticket

## Workflow

Follow these steps in order whenever creating a Jira ticket.

1. **Check authorization first**
   - Verify the Atlassian/Jira MCP server is authenticated before drafting or creating the ticket.
   - If authentication is missing or expired, ask the user to authenticate and wait until authorization succeeds.
   - Do not create or attempt to create a Jira ticket until authorization is confirmed.

2. **Collect required ticket fields**
   - The following fields are required. For each field that is not provided or cannot be inferred from the user's request, stop and ask the user to supply it before proceeding. Do not draft the ticket until all required fields are known.
   - Required fields:
     - Project: default to `CNAPP` (China App) unless the user specifies otherwise
     - Parent task — ask if not provided
     - Labels — see **Label Rules** section below; ask for any required label category that is missing
     - Agile team: `Team Lóng` (fixed, no need to ask)
     - Platform: Android or iOS — ask if not clear from context
     - Summary/title — ask if not provided
     - Description — ask if not provided
     - Issue type — infer from context (bug, task, story, subtask); ask only if it cannot be determined
     - Custom Field 1 — ask if not provided
     - Custom Field 2 — optional, default is `0` if not provided
   - Ask for all missing fields at once in a single message rather than one field at a time, so the user can fill them in together.

3. **Compute Story Points**
   - Story Points is automatically set to `max(Custom Field 1, Custom Field 2)`.
   - Custom Field 2 defaults to `0` when not provided by the user.
   - Never ask the user for Story Points directly; always derive it.

4. **Apply label rules**

   Labels are divided into three tiers:

   **Tier 1 — Business Domain (exactly one required)**
   Select exactly one from: `Commerce`, `Loyalty`, `Trips`, `Content`, `Platform`
   Ask the user which domain applies if it cannot be inferred.

   **Tier 2 — Bug Category (exactly one required when issue type is Bug)**
   Select exactly one from: `StoryBug`, `RegressionBug`, `ProdKnownIssue`, `ProdIncident`
   Ask the user which category applies if it cannot be inferred.

   **Tier 3 — Optional labels (zero or more)**
   Any combination of: `Compliance`, `NoCodeChanges`, `BugReviewed`, `DevOnly`, `QAOnly`, `Android`, `iOS`
   Include only when the user explicitly requests them.

5. **Apply title prefix**
   - Android tickets must start with `[Android]`.
   - iOS tickets must start with `[iOS]`.
   - If the platform is unclear, ask the user before drafting the ticket.
   - Do not duplicate the prefix if the user already included it.

6. **Draft the ticket**
   - Build the Jira ticket content using the required fields.
   - Keep the description clear and implementation-ready.
   - Include acceptance criteria when the user's request implies expected behavior.

7. **Present before creating**
   - Show the full proposed Jira ticket content to the user before creating it.
   - Ask for explicit approval using AskQuestion when available:
     - `Yes, create the ticket`
     - `No, I want to modify it`
   - If the user wants changes, wait for the revised content or clarification, then present the updated draft again.
   - Only create the Jira ticket after explicit approval.

8. **Create the Jira ticket**
   - Use the approved content exactly, except for any Jira-specific field IDs or formatting required by the tool.
   - Set project to `CNAPP` (China App) unless the user specified a different project.
   - Set Agile team to `Team Lóng`.
   - Set Story Points to `max(Custom Field 1, Custom Field 2)` as computed in step 3.
   - Set the parent task, sprint, and label fields from the approved draft.
   - After creation, report the Jira key and link.

## Draft Format

Use this format when presenting the ticket for approval:

```markdown
Summary: [Android] ...

Issue type: ...
Project: CNAPP (China App)
Parent task: ...
Sprint: ...
Labels: <Business Domain label>, [<Bug Category label>], [<optional labels>]
Agile team: Team Lóng
Platform: Android
Custom Field 1: ...
Custom Field 2: ... (default 0)
Story Points: max(Custom Field 1, Custom Field 2) = ...

Description:
...

Acceptance criteria:
- ...
```

## Guardrails

- Never skip the authorization check.
- Never create the ticket before the user approves the draft.
- Never draft the ticket until all required fields are collected — prompt the user for any that are missing.
- Batch all missing-field questions into a single message rather than asking one at a time.
- If the request mentions Android, use `[Android]`. If it mentions iOS, use `[iOS]`.
- Default project is `CNAPP` (China App); only use a different project if the user explicitly specifies one.
- Always require exactly one Business Domain label; never create a ticket without one.
- Always require exactly one Bug Category label for bug tickets; never create a bug ticket without one.
- Never ask the user for Story Points; always compute it as `max(Custom Field 1, Custom Field 2)`.
- Custom Field 2 defaults to `0` unless the user provides a value.
