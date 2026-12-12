---
name: search-marriott-knowledge
description: 'Search across company knowledge bases (Confluence, Jira, internal docs) to find and explain internal concepts, processes, and technical details. When an agent needs to: (1) Find or search for information about systems, terminology, processes, deployment, authentication, infrastructure, architecture, or technical concepts, (2) Search internal documentation, knowledge base, company docs, or our docs, (3) Explain what something is, how it works, or look up information, or (4) Synthesize information from multiple sources. Searches in parallel and provides cited answers.'
---

# Search Company Knowledge

Modified from https://github.com/atlassian/atlassian-mcp-server/blob/main/skills/search-company-knowledge/SKILL.md

## Keywords

find information, search company knowledge, look up, what is, explain, company docs, internal documentation, Confluence search, Jira search, our documentation, internal knowledge, knowledge base, search for, tell me about, get information about, company systems, terminology, find everything about, what do we know about, deployment, authentication, infrastructure, processes, procedures, how to, how does, our systems, our processes, internal systems, company processes, technical documentation, engineering docs, architecture, configuration, search our docs, search internal docs, find in our docs

## Overview

Search across siloed company knowledge systems (Confluence, Jira, internal documentation) to find comprehensive answers to questions about internal concepts, systems, and terminology. This skill performs parallel searches across multiple sources and synthesizes results with proper citations.

**Use this skill when:** Users ask about internal company knowledge that might be documented in Confluence pages, Jira tickets, or internal documentation.

---

## Workflow

Follow this 5-step process to provide comprehensive, well-cited answers:

### Step 1: Identify Search Query

Extract the core search terms from the user's question.

**Examples:**

- User: "Find everything about Stratus minions" -> Search: "Stratus minions"
- User: "What do we know about the billing system?" -> Search: "billing system"
- User: "Explain our deployment process" -> Search: "deployment process"

**Consider:**

- Main topic or concept
- Any specific system/component names
- Technical terms or jargon

---

### Step 2: Execute Parallel Search

Search across all available knowledge sources simultaneously for comprehensive coverage.

#### Option A: Targeted Confluence Search (Recommended First)

Use **`searchConfluenceUsingCql`** to search Confluence:

```
searchConfluenceUsingCql(
  cloudId="https://marriottcloud.atlassian.net",
  cql="text ~ 'search terms' OR title ~ 'search terms'",
  limit=10
)
```

**Example CQL patterns:**

```
text ~ "authentication" AND type = page
text ~ "authentication" AND space = "CNENGG" AND type = page
title ~ "deployment guide"
```

#### Option B: Targeted Jira Search

Use **`searchJiraIssuesUsingJql`** for Jira:

```
searchJiraIssuesUsingJql(
  cloudId="https://marriottcloud.atlassian.net",
  jql="text ~ 'search terms' AND project = CNENGG",
  maxResults=10
)
```

**Example JQL patterns:**

```
text ~ "deployment" AND project = CNENGG
summary ~ "authentication" AND type = Bug AND project = CNENGG
text ~ "deployment" AND created >= -90d AND project = CNENGG
```

#### Search Strategy

1. Start with Confluence CQL search — most documentation lives there
2. Follow up with Jira JQL if looking for tickets, bugs, or implementation details
3. If results mention specific pages/tickets, fetch them for details

---

### Step 3: Fetch Detailed Content

After identifying relevant sources, fetch full content for comprehensive answers.

#### For Confluence Pages

```
getConfluencePage(
  cloudId="https://marriottcloud.atlassian.net",
  pageId="[page ID from search results]",
  contentFormat="markdown"
)
```

#### For Jira Issues

```
getJiraIssue(
  cloudId="https://marriottcloud.atlassian.net",
  issueIdOrKey="CNENGG-123"
)
```

#### Prioritization

1. **Official documentation pages** (Confluence pages with "guide", "documentation", "overview" in title)
2. **Recent/relevant issues** (Jira tickets that are relevant and recent)
3. **Additional context** (related pages mentioned in initial results)

Don't fetch everything — be selective based on relevance.

---

### Step 4: Synthesize Results

Combine information from multiple sources into a coherent answer.

1. **Direct Answer First** — clear, concise answer to the question
2. **Detailed Explanation** — organized by topic, not by source
3. **Source Attribution** — "According to [source], ..."
4. **Highlight Discrepancies** — if sources conflict, note explicitly
5. **Provide Context** — mention if information is outdated or in development

---

### Step 5: Provide Citations

Always include links to source materials.

**For Confluence pages:**

```
**Source:** [Page Title](https://marriottcloud.atlassian.net/wiki/spaces/SPACE/pages/123456)
```

**For Jira issues:**

```
**Related Tickets:**
- [CNENGG-123](https://marriottcloud.atlassian.net/browse/CNENGG-123) - Brief description
```

---

## Search Best Practices

**Do:**

- Use specific technical terms: "OAuth authentication flow"
- Include system names: "Stratus minions"
- Try variations if first search fails: "deploy process" -> "deployment pipeline"

**Don't:**

- Be too generic: "how things work"
- Use full sentences as search terms
- Include filler words: "the", "our", "about"

---

## When NOT to Use This Skill

This skill is for **internal company knowledge only**. Do NOT use for:

- General technology questions (use training knowledge)
- External documentation (use web search)
- Company-agnostic questions

---

## Quick Reference

**Follow-up tools:**

- `getConfluencePage(cloudId, pageId, contentFormat)` - Get full page content
- `getJiraIssue(cloudId, issueIdOrKey)` - Get full issue details
- `searchConfluenceUsingCql(cloudId, cql)` - Targeted Confluence search
- `searchJiraIssuesUsingJql(cloudId, jql)` - Targeted Jira search

**Answer structure:**

1. Direct answer
2. Detailed explanation
3. Source attribution
4. Discrepancies (if any)
5. Citations with links

**Remember:**

- Parallel search > Sequential search
- Synthesize, don't just list
- Always cite sources
- Note conflicts explicitly
- Be clear about gaps in documentation
- Always use `limit=10` or `maxResults=10` for search operations
