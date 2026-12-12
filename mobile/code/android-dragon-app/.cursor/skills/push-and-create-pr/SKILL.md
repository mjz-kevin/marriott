---
name: push-and-create-pr
description: Push current branch to remote and create a pull request to a target branch. Use when the user wants to push changes and open a PR, mentions pushing and creating a PR together, or asks to push to remote and open a pull request.
---

# Push and Create PR

This skill automates the workflow of pushing the current branch to remote and creating a pull request.

## Workflow

Follow these steps in order:

1. **Run code review first** (MANDATORY)
   - Before pushing or creating PR, ALWAYS invoke the code-reviewer subagent
   - Use: `Task(subagent_type="code-reviewer", prompt="Review all changes before creating PR", description="Pre-PR code review", run_in_background=false)`
   - Wait for code review to complete
   - If critical issues are found, inform the user and ask if they want to proceed or fix issues first
   - Use AskQuestion tool: "Code review found [X] critical issues. Do you want to proceed with PR creation or fix issues first?"

2. **Check git status**
   - Verify you're on a branch (not detached HEAD)
   - Check if there are uncommitted changes that should be committed first
   - Verify the branch tracks a remote or needs `-u` flag

3. **Determine target branch**
   - If user has already specified a target branch in their request, use it
   - If not specified, present common target branches and let the user select:
     - `main`
     - `master`
     - `dev`
   - Use the AskQuestion tool to let the user choose the target branch
   - Wait for user selection before proceeding

4. **Push to remote**
   - If branch already tracks remote: `git push`
   - If new branch: `git push -u origin HEAD`
   - Wait for push to complete successfully

5. **Analyze changes for PR**
   - Run `git log [base-branch]...HEAD` to see all commits in this branch
   - Run `git diff [base-branch]...HEAD` to understand the full scope of changes
   - Review the commit history to understand the overall purpose
   - **Extract Jira ticket**: Look for CNAPP-XXXX pattern in commit messages

6. **Draft and review PR information**
   - Draft the PR title and body based on the changes analyzed
   - Present the drafted PR information in a clear, structured format:
     ```
     Title: [proposed title]
     
     Body:
     [proposed body with Jira ticket if found, summary, and test plan]
     ```
   - Use the AskQuestion tool to ask: "Does this PR information look good?"
     - Option 1: "Yes, create the PR" 
     - Option 2: "No, I want to modify it"
   - If user selects "Yes": proceed to step 6
   - If user selects "No": 
     - Say: "Please modify the current draft above and send me the updated version when you're ready."
     - Wait for the user to send their modified version of the draft

7. **Check GitHub CLI availability and authentication**
   - After user approval, check if `gh` command is available
   - If not available, install it using: `brew install gh`
   - Check authentication status with: `gh auth status`
   - If not authenticated, run: `gh auth login` and follow the prompts
   - Wait for authentication to complete before proceeding

8. **Create pull request**
   - After user approval, use `gh pr create` with the approved title and body
   - Title should summarize the overall change (not just the last commit)
   - Body MUST include (in this order):
     - **Jira ticket link** (if found): `Jira ticket: https://marriottcloud.atlassian.net/browse/CNAPP-XXXX`
     - Summary section with bullet points
     - Test plan or checklist
   - Use HEREDOC for the body to ensure proper formatting

## Example Commands

```bash
# Check status and get commits
git status
git log main...HEAD

# Extract Jira ticket from commits
# Look for pattern CNAPP-XXXX in commit messages

# Push new branch
git push -u origin HEAD

# Draft PR and present to user for review before creating
# Wait for user approval with drafted title and body

# Check if gh CLI is available, install if needed
which gh || brew install gh

# Check GitHub CLI authentication status
gh auth status

# If not authenticated, login first
gh auth login

# Create PR with Jira ticket (if found) - ONLY after user approval AND authentication
gh pr create --title "Add user authentication feature" --body "$(cat <<'EOF'
Jira ticket: https://marriottcloud.atlassian.net/browse/CNAPP-1234

## Summary
- Implement JWT-based authentication
- Add login/logout endpoints
- Add middleware for protected routes

## Test plan
- [ ] Test login with valid credentials
- [ ] Test login with invalid credentials
- [ ] Test protected routes require authentication
- [ ] Test token expiration

EOF
)"

# Create PR without Jira ticket (if not found)
gh pr create --title "Add user authentication feature" --body "$(cat <<'EOF'
## Summary
- Implement JWT-based authentication
- Add login/logout endpoints
- Add middleware for protected routes

## Test plan
- [ ] Test login with valid credentials
- [ ] Test login with invalid credentials
- [ ] Test protected routes require authentication
- [ ] Test token expiration

EOF
)"
```

## Handling Edge Cases

**Uncommitted changes**: If there are uncommitted changes, inform the user and ask if they want to commit them first.

**No commits to push**: If the branch is up to date with remote, inform the user there's nothing to push.

**PR already exists**: If `gh pr create` fails because a PR already exists, inform the user and provide the existing PR URL.

**No gh CLI**: If `gh` command is not available, automatically install it using `brew install gh`. If brew is not available, provide instructions to install GitHub CLI manually.

**Not authenticated**: If `gh auth status` shows the user is not authenticated, run `gh auth login` to authenticate before creating the PR.

**User rejects PR draft**: If the user selects "No, I want to modify it", instruct them to modify the current draft that was just presented and send back the updated version. Then present their modified version with yes/no options for confirmation. Repeat until approved.

**No Jira ticket found**: If no CNAPP-XXXX pattern is found in any commit message, create the PR without the Jira ticket link. Do not add a placeholder or ask the user - simply omit the Jira line.

**Multiple Jira tickets**: If multiple CNAPP-XXXX tickets are found, use the first one encountered in the commit history.

## Jira Ticket Extraction

Search all commit messages for the pattern `CNAPP-XXXX` where XXXX is a number (e.g., CNAPP-1234, CNAPP-567).

Common locations in commit messages:
- At the beginning: `CNAPP-1234: Add feature`
- In brackets: `[CNAPP-1234] Add feature`
- At the end: `Add feature (CNAPP-1234)`
- In the body of the commit message

Use regex pattern to extract: `CNAPP-\d+`

## Important Notes

- NEVER update git config
- DO NOT push with `--force` unless explicitly requested
- Always analyze ALL commits in the branch, not just the latest one
- PR title and body should reflect the entire branch's changes
- **ALWAYS let the user select the target branch unless they've already specified it**
- **ALWAYS present the drafted PR information with Yes/No options for user confirmation**
- **If user selects No, let them modify the current draft and send back the updated version**
- **Check for `gh` CLI availability and install via brew if missing**
- **Verify GitHub CLI authentication status and login if needed**
- Return the PR URL when complete
