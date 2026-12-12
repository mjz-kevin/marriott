# Code Review Setup

## Quick Start

### Run a Manual Review

```
/code-reviewer
```

Or:

```
/code-review
Review my code
Review recent changes
```

### Create a PR with Review

```
Push and create PR
```

The push-and-create-pr skill runs code review before creating the PR.

---

## Components

### 1. Code Review Agent

**File**: `.cursor/agents/code-reviewer.md`

Senior Android/Kotlin code reviewer that analyzes changes for:
- Code style and naming conventions
- Kotlin standards (explicitly loads `.cursor/rules/kotlin-code-standards.mdc`)
- Android architecture compliance
- Security issues
- Performance considerations
- Testing requirements

### 2. Hooks Configuration

**File**: `.cursor/hooks.json`

- **`subagentStop`**: After the `code-reviewer` subagent completes, automatically handles feedback based on context:
  - **Remote PR**: Posts comments directly on the PR with specific code feedback
  - **Local changes**: Applies fixes one by one after presenting issues to the user
- **Timeout**: 3 seconds
- **Does not start reviews** - Only runs after a review that was already invoked manually, via chat, or through the PR workflow

### 3. Hook Scripts

**File**: `.cursor/hooks/after-subagent-review.sh`

The hook automatically detects the review context and takes appropriate action:

#### Remote PR Review (when PR exists for current branch)
- Detects active PR using `gh pr view`
- Extracts review feedback from code-reviewer
- Posts comments on the PR with:
  - Specific code locations
  - Review feedback and suggestions
  - Recommended actions
- Groups related issues together

#### Local Changes Review (manual trigger or pre-PR)
- Presents all issues found by code-reviewer
- Asks user for confirmation
- Applies fixes one by one in priority order:
  1. Critical issues first
  2. Important improvements
  3. Minor suggestions
- Verifies each fix
- Provides summary of changes made

### 4. Push-and-Create-PR Skill

**File**: `.cursor/push-and-create-pr/SKILL.md`

- Step 1 is mandatory code review before PR creation
- Invokes `code-reviewer` synchronously
- Asks whether to fix critical issues or proceed

---

## How It Works

### Scenario 1: Manual Review (Local Changes)

```
You type: /code-reviewer
  └─→ Agent runs git status & git diff
      └─→ Analyzes changed files
          └─→ Checks: style, quality, architecture, security
              └─→ Returns findings by priority:
                  🔴 Critical Issues (must fix)
                  🟡 Warnings (should fix)
                  🟢 Suggestions (consider)
                  └─→ subagentStop hook fires
                      └─→ after-subagent-review.sh detects local context
                          └─→ Agent presents issues to user
                              └─→ Asks for confirmation
                                  └─→ Applies fixes one by one
```

### Scenario 2: PR Review (Remote)

```
You provide: PR URL or on branch with active PR
  └─→ /code-reviewer analyzes PR changes
      └─→ Returns findings
          └─→ subagentStop hook fires
              └─→ after-subagent-review.sh detects PR context
                  └─→ Agent posts comments on PR with:
                      • Specific code locations
                      • Review feedback
                      • Recommended actions
```

### Scenario 3: PR Creation Workflow

```
You type: "Push and create PR"
  └─→ push-and-create-pr skill activates
      └─→ STEP 1: Runs code-reviewer (mandatory)
          └─→ Shows review results
              └─→ If critical issues found:
                  "Fix issues first or proceed anyway?"
                  └─→ Hook applies fixes if requested
                      └─→ Continue PR creation flow
```

---

## Manual Usage

Invoke the code reviewer in any of these ways:

```
/code-reviewer
/code-review
Review my recent changes
Review this code
```

The agent will:
1. Run `git status` and `git diff` to find changed files
2. Analyze code against Android/Kotlin standards
3. Return structured feedback with priority levels
4. Trigger the post-review follow-up hook

---

## PR Workflow Integration

The code review is integrated into the PR creation workflow:

1. You ask to create a PR
2. Code review runs first as a mandatory step
3. Review results are displayed
4. If critical issues are found, you're asked to fix them or proceed
5. PR creation continues

This ensures all code is reviewed before it reaches GitHub.

---

## Configuration & Customization

### Disable Post-Review Follow-Up

To disable the follow-up reminder after reviews:

```bash
mv .cursor/hooks.json .cursor/hooks.json.disabled
```

Re-enable:

```bash
mv .cursor/hooks.json.disabled .cursor/hooks.json
```

Or remove the `subagentStop` block from `.cursor/hooks.json`.

### Customize Review Rules

Edit `.cursor/agents/code-reviewer.md` to:
- Add custom review areas
- Modify output format
- Change priority levels
- Add project-specific checks
- Adjust for team conventions

### Customize Follow-Up Messages

Edit `.cursor/hooks/after-subagent-review.sh` to:
- Change reminder text
- Add project-specific next steps
- Include team-specific workflows

---

## Troubleshooting

### Code Review Not Running

**Symptoms**: `/code-reviewer` doesn't work or gives no output

**Solutions**:
1. Verify the agent file exists:
   ```bash
   ls -la .cursor/agents/code-reviewer.md
   ```
2. Run manually with `/code-reviewer` or `/code-review`
3. Check git status: the reviewer uses `git diff` for changed files
   ```bash
   git status
   ```
4. Ensure you have uncommitted changes to review

### Post-Review Hook Not Firing

**Symptoms**: No follow-up reminder after review completes

**Solutions**:
1. Restart Cursor IDE (hooks are loaded at startup)
2. Check `.cursor/hooks.json` syntax:
   ```bash
   jq . .cursor/hooks.json
   ```
3. Verify hook scripts exist and are readable:
   ```bash
   ls -la .cursor/hooks/
   ```
4. Check script syntax:
   ```bash
   bash -n .cursor/hooks/after-subagent-review.sh
   ```
5. Check Cursor's **Hooks** settings tab or **Hooks** output channel
6. Confirm the workspace is trusted (required for project hooks)

### Scripts Fail to Execute

**Symptoms**: Hook errors in Cursor output channel

**Solutions**:
1. Verify `jq` is installed:
   ```bash
   which jq
   ```
   Install if needed: `brew install jq` (macOS)
2. Check script syntax:
   ```bash
   bash -n .cursor/hooks/after-subagent-review.sh
   ```
3. Review logs in Cursor's Hooks output channel
4. Ensure scripts have proper line endings (Unix/LF, not Windows/CRLF)

### Review Runs but Gives Generic Feedback

**Symptoms**: Review completes but feedback is not specific

**Solutions**:
1. Ensure you have uncommitted changes:
   ```bash
   git status
   git diff
   ```
2. Check that changed files are Kotlin/Android files
3. Review `.cursor/agents/code-reviewer.md` for focus areas
4. Verify Android architecture rules are in place

---

## Testing the Setup

### Test Manual Review

1. Make a small change to a Kotlin file:
   ```kotlin
   // Add a TODO comment or modify a function
   ```
2. Run `/code-reviewer`
3. Confirm you receive structured review feedback
4. Optionally confirm the post-review follow-up appears

### Test PR Workflow

1. Create a branch with some changes:
   ```bash
   git checkout -b test-review
   # Make changes
   git add .
   ```
2. Say "Push and create PR" in Cursor chat
3. Verify code review runs before PR creation
4. Check that you're prompted about any issues

---

## Dependencies

- **jq**: Required for JSON parsing in hook scripts
  - Install: `brew install jq` (macOS)
  - Test: `which jq`

- **gh CLI**: Required for PR creation
  - Auto-installed by push-and-create-pr skill
  - Install manually: `brew install gh`
  - Test: `which gh`

- **git**: Required for diff and status commands
  - Pre-installed on macOS
  - Test: `which git`

---

## File Structure

```
.cursor/
├── agents/
│   └── code-reviewer.md              # Code review agent definition
├── hooks/
│   └── after-subagent-review.sh      # Post-review follow-up script
├── hooks.json                         # Hook configuration (subagentStop only)
├── rules/
│   ├── android-app-architecture.mdc   # Android architecture guidelines
│   ├── kotlin-code-standards.mdc      # Kotlin coding standards
│   └── code-review-workflow.mdc       # Workflow integration guide
├── push-and-create-pr/
│   └── SKILL.md                       # PR creation skill (with review)
└── README.md                          # This file
```

---

## Best Practices

1. **Address critical issues immediately** - Don't ignore critical findings from the reviewer
2. **Review before committing** - Run `/code-reviewer` before each commit or push
3. **Use in PR workflow** - Let the push-and-create-pr skill run review before PR creation
4. **Keep rules updated** - Update `.cursor/agents/code-reviewer.md` as the project evolves
5. **Review the reviewer** - If feedback isn't helpful, customize the agent definition
6. **Fix issues in place** - Address findings before moving to the next task

---

## Success Criteria

You'll know the setup is working when:
- `/code-reviewer` or `/code-review` analyzes your changes
- PR creation runs code review first
- You receive structured feedback by priority (Critical, Warnings, Suggestions)
- A follow-up reminder appears after the review completes
- Critical issues are flagged before code reaches GitHub

---

## See Also

- [Android Architecture Rules](.cursor/rules/android-app-architecture.mdc)
- [Kotlin Code Standards](.cursor/rules/kotlin-code-standards.mdc)
- [Code Review Workflow](.cursor/rules/code-review-workflow.mdc)
- [Push and Create PR Skill](.cursor/push-and-create-pr/SKILL.md)
