"""Upstream MCP proxy: aggregate official MCP servers behind this gateway.

For every upstream the caller's token carries a credential for, the gateway:
  tools/list  -> fetches the upstream tool list with THAT user's credential, prefixes names
                 (`<prefix>__<tool>`), and merges them into its own list;
  tools/call  -> strips the prefix and forwards the call to the right upstream, again with the
                 caller's own credential, then writes one audit line (who / which AI / which tool).

Two upstream transports:
  http  - remote MCP (streamable HTTP); the credential goes into a request header.
  stdio - official local MCP package (Harness / Figma / GitHub); one child process per
          (user, upstream) from stdio_pool, the credential goes into that child's env only.

Upstreams come from MCPGW_UPSTREAMS (JSON) or, if unset, ~/.marriott-mcp-gateway/upstreams.json:
  {"harness": {"transport": "stdio", "backend": "harness",
               "command": "node", "args": ["~/.marriott-mcp-gateway/mcp-offline/harness-mcp-v2/node_modules/harness-mcp-v2/build/index.js"],
               "env": {"HARNESS_BASE_URL": "https://marriott.harness.io"},
               "cred_env": {"HARNESS_API_KEY": "api_key", "HARNESS_ACCOUNT_ID": "account_id"}},
   "remote": {"transport": "http", "url": "https://example/mcp", "backend": "github",
              "auth": "bearer", "field": "token"}}
"""

import asyncio
import json
import logging
import os
import time
import uuid

import httpx2
from mcp import ClientSession
from mcp.client.streamable_http import streamable_http_client
from mcp.server.mcpserver.exceptions import ToolError
from mcp.types import CallToolResult, TextContent, Tool

from . import config, creds, stdio_pool
from .creds import NotBound
from .identity import caller

log = logging.getLogger("mcpgw.proxy")
audit_log = logging.getLogger("mcpgw.audit")
SEP = "__"
TOOLS_TTL = 300  # seconds to cache one user's upstream tool list


def upstreams() -> dict:
    raw = os.environ.get("MCPGW_UPSTREAMS")
    if raw:
        d = json.loads(raw)
    else:
        path = config.HOME / "upstreams.json"
        d = json.loads(path.read_text()) if path.exists() else {}
    return {k: v for k, v in d.items() if isinstance(v, dict) and not k.startswith("_")}  # skip _comment


def _headers(up: dict) -> dict:
    cred = creds.get(up["backend"])  # caller's own credential, decrypted from their token
    value = cred[up.get("field", "token")]
    if up.get("auth", "bearer") == "bearer":
        return {"Authorization": f"Bearer {value}"}
    return {up["auth"]: value}


async def _session_call(name: str, up: dict, fn):
    if up.get("transport", "http") == "stdio":
        async with stdio_pool.use(caller().sub, name, up, creds.get(up["backend"])) as s:
            return await fn(s)
    http = httpx2.AsyncClient(headers=_headers(up), timeout=60)
    async with streamable_http_client(up["url"], http_client=http) as (read, write, *_):
        async with ClientSession(read, write) as s:
            await s.initialize()
            return await fn(s)


_cache: dict[tuple[str, str], tuple[float, list[Tool]]] = {}


async def _tools_of(who, name: str, up: dict) -> list[Tool]:
    key = (who.sub, name)
    hit = _cache.get(key)
    if not hit or hit[0] < time.monotonic():
        try:
            tools = (await _session_call(name, up, lambda s: s.list_tools())).tools
        except Exception as e:  # one broken upstream must not break the whole list
            log.warning(json.dumps({"event": "upstream_list_failed", "upstream": name, "sub": who.sub,
                                    "error": f"{type(e).__name__}: {str(e)[:200]}"}))
            return []
        hit = (time.monotonic() + TOOLS_TTL, tools)
        _cache[key] = hit
    return [t.model_copy(update={"name": f"{up.get('prefix', name)}{SEP}{t.name}",
                                 "description": f"[{name}] {t.description or ''}".strip()})
            for t in hit[1]]


async def list_upstream_tools() -> list[Tool]:
    who = caller()
    ups = [(n, u) for n, u in upstreams().items() if u["backend"] in who.bound]  # unbound: hidden
    lists = await asyncio.gather(*(_tools_of(who, n, u) for n, u in ups))  # cold starts in parallel
    return [t for ts in lists for t in ts]


def route(tool_name: str) -> tuple[str, dict, str] | None:
    if SEP not in tool_name:
        return None
    prefix, inner = tool_name.split(SEP, 1)
    for name, up in upstreams().items():
        if up.get("prefix", name) == prefix:
            return name, up, inner
    return None


async def call_upstream(name: str, up: dict, inner: str, arguments: dict) -> CallToolResult:
    who = caller()
    cid, t0, outcome = uuid.uuid4().hex[:12], time.monotonic(), "ok"
    try:
        if up["backend"] not in who.bound:
            raise NotBound(up["backend"])
        res = await _session_call(name, up, lambda s: s.call_tool(inner, arguments))
        if res.is_error:
            outcome = "upstream_error"
        return res
    except NotBound as e:
        outcome = "not_bound"
        raise ToolError(str(e)) from None
    except stdio_pool.PoolBusy as e:
        outcome = "busy"
        raise ToolError(str(e)) from None
    except Exception as e:
        outcome = "error"
        return CallToolResult(content=[TextContent(type="text", text=f"{name} upstream failed: {type(e).__name__}: {str(e)[:300]}")],
                              is_error=True)
    finally:
        audit_log.info(json.dumps({"cid": cid, "sub": who.sub, "agent": who.agent, "backend": name,
                                   "tool": inner, "via": "proxy", "outcome": outcome,
                                   "ms": int((time.monotonic() - t0) * 1000)}))


def install(mcp) -> None:
    """Wrap the server's list/call so upstream tools appear and route transparently."""
    local_list, local_call = mcp.list_tools, mcp.call_tool

    async def list_tools():
        return [*await local_list(), *await list_upstream_tools()]

    async def call_tool(name, arguments, context=None):
        r = route(name)
        if r is None:
            return await local_call(name, arguments, context)
        return await call_upstream(*r, arguments)

    mcp.list_tools, mcp.call_tool = list_tools, call_tool
