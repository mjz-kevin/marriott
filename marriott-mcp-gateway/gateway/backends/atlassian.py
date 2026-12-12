"""Jira + Confluence Cloud via REST, Basic auth with the caller's own email + API token."""

import base64
import re

from .. import config, creds
from ..http import clip, request


def _h(sub: str) -> dict:
    c = creds.get("atlassian")
    basic = base64.b64encode(f"{c['email']}:{c['api_token']}".encode()).decode()
    return {"Authorization": f"Basic {basic}", "Accept": "application/json"}


def _adf_text(node) -> str:
    """Flatten Atlassian Document Format to plain text."""
    if isinstance(node, dict):
        if node.get("type") == "text":
            return node.get("text", "")
        sep = "\n" if node.get("type") in ("paragraph", "heading", "listItem", "tableRow") else ""
        return "".join(_adf_text(c) for c in node.get("content", [])) + sep
    if isinstance(node, list):
        return "".join(_adf_text(c) for c in node)
    return ""


def _html_text(html: str) -> str:
    text = re.sub(r"<(br|/p|/h\d|/li|/tr)[^>]*>", "\n", html)
    text = re.sub(r"<[^>]+>", "", text)
    return re.sub(r"\n{3,}", "\n\n", text).strip()


# ---------------------------------------------------------------- Jira
async def jira_whoami(sub: str) -> dict:
    u = (await request("atlassian", "GET", f"{config.ATLASSIAN_SITE}/rest/api/3/myself", headers=_h(sub))).json()
    return {"accountId": u.get("accountId"), "displayName": u.get("displayName"), "email": u.get("emailAddress")}


async def jira_get_issue(sub: str, key: str) -> dict:
    r = await request(
        "atlassian", "GET", f"{config.ATLASSIAN_SITE}/rest/api/3/issue/{key}",
        headers=_h(sub),
        params={"fields": "summary,status,issuetype,assignee,reporter,priority,labels,description,parent,fixVersions"},
    )
    i = r.json()
    f = i["fields"]
    return {
        "key": i["key"],
        "url": f"{config.ATLASSIAN_SITE}/browse/{i['key']}",
        "summary": f.get("summary"),
        "type": (f.get("issuetype") or {}).get("name"),
        "status": (f.get("status") or {}).get("name"),
        "priority": (f.get("priority") or {}).get("name"),
        "assignee": (f.get("assignee") or {}).get("displayName"),
        "reporter": (f.get("reporter") or {}).get("displayName"),
        "labels": f.get("labels", []),
        "parent": (f.get("parent") or {}).get("key"),
        "fixVersions": [v["name"] for v in f.get("fixVersions", [])],
        "description": clip(_adf_text(f.get("description")).strip()),
    }


async def jira_search(sub: str, jql: str, limit: int = 20) -> list[dict]:
    r = await request(
        "atlassian", "POST", f"{config.ATLASSIAN_SITE}/rest/api/3/search/jql",
        headers={**_h(sub), "Content-Type": "application/json"},
        json={"jql": jql, "maxResults": min(limit, 100), "fields": ["summary", "status", "issuetype", "assignee"]},
    )
    return [
        {"key": i["key"], "summary": i["fields"].get("summary"),
         "type": (i["fields"].get("issuetype") or {}).get("name"),
         "status": (i["fields"].get("status") or {}).get("name"),
         "assignee": (i["fields"].get("assignee") or {}).get("displayName")}
        for i in r.json().get("issues", [])
    ]


# ---------------------------------------------------------------- Confluence
async def confluence_search(sub: str, cql: str, limit: int = 10) -> list[dict]:
    r = await request(
        "atlassian", "GET", f"{config.ATLASSIAN_SITE}/wiki/rest/api/search",
        headers=_h(sub), params={"cql": cql, "limit": min(limit, 50)},
    )
    out = []
    for x in r.json().get("results", []):
        c = x.get("content") or {}
        out.append({"id": c.get("id"), "type": c.get("type"), "title": c.get("title") or x.get("title"),
                    "space": (x.get("resultGlobalContainer") or {}).get("title"),
                    "url": config.ATLASSIAN_SITE + "/wiki" + (x.get("url") or "")})
    return out


async def confluence_get_page(sub: str, page_id: str) -> dict:
    r = await request(
        "atlassian", "GET", f"{config.ATLASSIAN_SITE}/wiki/api/v2/pages/{page_id}",
        headers=_h(sub), params={"body-format": "storage"},
    )
    p = r.json()
    html = ((p.get("body") or {}).get("storage") or {}).get("value", "")
    return {
        "id": p["id"], "title": p.get("title"), "status": p.get("status"),
        "version": (p.get("version") or {}).get("number"),
        "url": config.ATLASSIAN_SITE + "/wiki" + ((p.get("_links") or {}).get("webui") or ""),
        "text": clip(_html_text(html)),
    }
