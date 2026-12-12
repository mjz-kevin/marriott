"""End-to-end check: real MCP client -> gateway over Streamable HTTP with the personal token.

  uv run python -m gateway.smoke --token-file token.txt [--jira-key APP-1] [--figma URL]
"""

import argparse
import asyncio
import json
from pathlib import Path

import httpx
import httpx2
from mcp import ClientSession
from mcp.client.streamable_http import streamable_http_client

from . import config


def _short(result) -> str:
    if result.is_error:
        return "ERROR " + " ".join(getattr(c, "text", "") for c in result.content)[:300]
    data = result.structured_content
    if data is None:
        data = " ".join(getattr(c, "text", "") for c in result.content)
    s = json.dumps(data, ensure_ascii=False) if not isinstance(data, str) else data
    return s[:400] + ("..." if len(s) > 400 else "")


async def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--token-file", type=Path, required=True)
    ap.add_argument("--url", default=config.AUDIENCE)
    ap.add_argument("--jira-key")
    ap.add_argument("--jql", default="assignee = currentUser() ORDER BY updated DESC")
    ap.add_argument("--cql", default='type = page ORDER BY lastmodified DESC')
    ap.add_argument("--figma")
    a = ap.parse_args()
    token = a.token_file.read_text().strip()

    # 1) no token -> must be 401
    async with httpx.AsyncClient() as c:
        r = await c.post(a.url, json={"jsonrpc": "2.0", "id": 1, "method": "ping"})
        print(f"[no token]  HTTP {r.status_code}  WWW-Authenticate={'yes' if 'www-authenticate' in r.headers else 'no'}")
        r = await c.post(a.url, headers={"Authorization": "Bearer forged.token.value"},
                         json={"jsonrpc": "2.0", "id": 1, "method": "ping"})
        print(f"[bad token] HTTP {r.status_code}")

    # 2) personal token -> full MCP session
    http = httpx2.AsyncClient(headers={"Authorization": f"Bearer {token}"}, timeout=90)
    async with streamable_http_client(a.url, http_client=http) as (read, write, *_):
        async with ClientSession(read, write) as s:
            init = await s.initialize()
            print(f"[initialize] server={init.server_info.name} protocol={init.protocol_version}")
            tools = (await s.list_tools()).tools
            print(f"[tools/list] {len(tools)} tools: {', '.join(t.name for t in tools)}")

            calls = [("whoami", {}), ("check_connections", {}),
                     ("jira_search", {"jql": a.jql, "limit": 3}),
                     ("confluence_search", {"cql": a.cql, "limit": 3})]
            if a.jira_key:
                calls.append(("jira_get_issue", {"key": a.jira_key}))
            if a.figma:
                calls.append(("figma_get_file", {"url_or_key": a.figma, "depth": 1}))
            calls.append(("figma_get_file", {"url_or_key": "abc"}))  # expect: not bound
            for name, args in calls:
                res = await s.call_tool(name, args)
                print(f"[{name}] {_short(res)}")

            # follow-up read on the first Confluence hit, to prove body retrieval works
            res = await s.call_tool("confluence_search", {"cql": a.cql, "limit": 1})
            hits = res.structured_content or {}
            hits = hits.get("result", hits) if isinstance(hits, dict) else hits
            if isinstance(hits, list) and hits and hits[0].get("id"):
                page = await s.call_tool("confluence_get_page", {"page_id": hits[0]["id"]})
                print(f"[confluence_get_page] {_short(page)[:200]}")


if __name__ == "__main__":
    asyncio.run(main())
