"""Marriott MCP gateway (plan C): one MCP, one personal token, tools implemented over REST.

Auth (MCP spec, OAuth 2.1): the gateway is also the authorization server. Cursor discovers it via
/.well-known/oauth-protected-resource/mcp, registers itself (/register), sends the user to
/authorize -> /oauth/login, and receives short-lived access + refresh tokens (oauth.py).
Manually pasted tokens from /portal keep working (same JWT format).

Request path:
  Cursor --Bearer JWT--> /mcp  (SDK verifies via oauth.Provider -> auth.PersonalTokenVerifier)
  tool handler -> caller() gives sub -> creds.get(backend) decrypts that user's credential
  from the token itself -> REST with it. The gateway reads only bind_ver from the vault.
"""

import contextlib
import functools
import json
import logging
import time
import uuid

from mcp.server.auth.settings import AuthSettings, ClientRegistrationOptions, RevocationOptions
from mcp.server.mcpserver import MCPServer
from mcp.server.mcpserver.exceptions import ToolError
from mcp.types import ToolAnnotations

from . import cms, config, oauth, portal, proxy, stdio_pool
from .backends import atlassian, figma, github, harness
from .creds import NotBound
from .http import DownstreamError
from .identity import caller
from .prefix import PrefixMiddleware

audit_log = logging.getLogger("mcpgw.audit")
RO = ToolAnnotations(readOnlyHint=True, openWorldHint=True)
provider = oauth.Provider()

mcp = MCPServer(
    name="marriott-mcp",
    version="0.2.0",
    instructions=(
        "Marriott tool gateway. Tools are prefixed by system: github_, jira_, confluence_, figma_, harness_. "
        "Every call runs as the token owner with that person's own credentials."
    ),
    auth_server_provider=provider,
    auth=AuthSettings(
        issuer_url=config.ISSUER,
        resource_server_url=config.AUDIENCE,
        validate_token_resource=True,  # token.resource must equal this server
        client_registration_options=ClientRegistrationOptions(enabled=True),
        revocation_options=RevocationOptions(enabled=True),
        required_scopes=None,  # omit scopes_supported: an empty list makes some clients send scope=""
    ),
)


def gated(backend: str):
    """Resolve the caller, map errors to tool errors, write one audit line per call."""

    def deco(fn):
        @functools.wraps(fn)
        async def wrapper(*args, **kwargs):
            who = caller()
            cid = uuid.uuid4().hex[:12]
            t0 = time.monotonic()
            outcome = "ok"
            try:
                return await fn(who.sub, *args, **kwargs)
            except NotBound as e:
                outcome = "not_bound"
                raise ToolError(str(e)) from None
            except DownstreamError as e:
                outcome = f"http_{e.status}"
                raise ToolError(str(e)) from None
            except Exception as e:  # network / TLS / parsing
                outcome = "error"
                raise ToolError(f"{backend} call failed: {type(e).__name__}: {e}") from None
            finally:
                audit_log.info(json.dumps({
                    "cid": cid, "sub": who.sub, "agent": who.agent, "backend": backend,
                    "tool": fn.__name__, "outcome": outcome,
                    "ms": int((time.monotonic() - t0) * 1000),
                }))

        # MCPServer derives the input schema from the signature: hide the injected `sub`.
        import inspect
        sig = inspect.signature(fn)
        wrapper.__signature__ = sig.replace(parameters=list(sig.parameters.values())[1:])
        return wrapper

    return deco


# ------------------------------------------------------------------ meta
@mcp.tool(annotations=RO)
async def whoami() -> dict:
    """Who the gateway thinks you are, and which tools your token carries credentials for."""
    who = caller()
    return {"sub": who.sub, "email": who.email, "agent": who.agent, "bound": list(who.bound)}


@mcp.tool(annotations=RO)
async def check_connections() -> dict:
    """Call each bound system once as you and report ok / error (no data returned)."""
    who = caller()
    probes = {"github": github.whoami, "atlassian": atlassian.jira_whoami,
              "figma": figma.whoami, "harness": harness.whoami}
    out = {}
    for name in who.bound:
        try:
            out[name] = {"ok": True, "as": await probes[name](who.sub)}
        except Exception as e:
            out[name] = {"ok": False, "error": str(e)[:300]}
    return out


@mcp.tool(annotations=RO)
async def upstream_status() -> dict:
    """Your own official-MCP child processes on the gateway (stdio upstreams): alive / in-flight / idle."""
    who = caller()
    return {"mine": stdio_pool.stats(who.sub), "gateway_total": stdio_pool.count(),
            "limit": stdio_pool.MAX_PROCS}


# ------------------------------------------------------------------ GitHub
@mcp.tool(annotations=RO)
@gated("github")
async def github_get_file(sub: str, owner: str, repo: str, path: str, ref: str | None = None) -> dict:
    """Read a file (or list a directory) from git.marriott.com. ref = branch, tag or SHA."""
    return await github.get_file(sub, owner, repo, path, ref)


@mcp.tool(annotations=RO)
@gated("github")
async def github_list_pull_requests(sub: str, owner: str, repo: str, state: str = "open", limit: int = 20) -> list[dict]:
    """List pull requests of a GHES repository. state = open | closed | all."""
    return await github.list_pull_requests(sub, owner, repo, state, limit)


@mcp.tool(annotations=RO)
@gated("github")
async def github_get_pull_request_files(sub: str, owner: str, repo: str, number: int) -> list[dict]:
    """Changed files of a pull request, with patches (truncated)."""
    return await github.get_pull_request_files(sub, owner, repo, number)


# ------------------------------------------------------------------ Jira
@mcp.tool(annotations=RO)
@gated("atlassian")
async def jira_get_issue(sub: str, key: str) -> dict:
    """Read one Jira issue by key, e.g. APP-1234 (description flattened to text)."""
    return await atlassian.jira_get_issue(sub, key)


@mcp.tool(annotations=RO)
@gated("atlassian")
async def jira_search(sub: str, jql: str, limit: int = 20) -> list[dict]:
    """Search Jira with JQL, e.g. project = APP AND status = "In process"."""
    return await atlassian.jira_search(sub, jql, limit)


# ------------------------------------------------------------------ Confluence
@mcp.tool(annotations=RO)
@gated("atlassian")
async def confluence_search(sub: str, cql: str, limit: int = 10) -> list[dict]:
    """Search Confluence with CQL, e.g. title ~ "PRD" AND space = DBU4."""
    return await atlassian.confluence_search(sub, cql, limit)


@mcp.tool(annotations=RO)
@gated("atlassian")
async def confluence_get_page(sub: str, page_id: str) -> dict:
    """Read a Confluence page body (storage HTML flattened to text)."""
    return await atlassian.confluence_get_page(sub, page_id)


# ------------------------------------------------------------------ Figma
@mcp.tool(annotations=RO)
@gated("figma")
async def figma_get_file(sub: str, url_or_key: str, depth: int = 2) -> dict:
    """Read a Figma file or one node (pass a figma.com URL with node-id to scope it). Returns a node tree summary."""
    return await figma.get_file(sub, url_or_key, depth)


@mcp.tool(annotations=RO)
@gated("figma")
async def figma_get_images(sub: str, url_or_key: str, node_ids: list[str], format: str = "png", scale: float = 2) -> dict:
    """Render Figma nodes to images; returns temporary download URLs per node id."""
    return await figma.get_images(sub, url_or_key, node_ids, format, scale)


# ------------------------------------------------------------------ Harness
@mcp.tool(annotations=RO)
@gated("harness")
async def harness_list_pipelines(sub: str, org: str, project: str, search: str = "", limit: int = 20) -> list[dict]:
    """List Harness pipelines in an org/project (read-only)."""
    return await harness.list_pipelines(sub, org, project, search, limit)


portal.register(mcp)            # /portal: issue a token in the browser (manual paste, fallback)
oauth.register(mcp, provider)   # /oauth/login: the page /authorize sends the browser to
cms.register(mcp, provider)     # /cms/api/*: CMS-hosted sign-in (MCPGW_CMS_LOGIN_URL + cms-trust.key)
proxy.install(mcp)              # official upstream MCPs (MCPGW_UPSTREAMS), forwarded with the caller's credential


def main() -> None:
    import uvicorn

    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(name)s %(message)s")
    for noisy in ("httpx", "httpx2", "mcp.server.streamable_http"):
        logging.getLogger(noisy).setLevel(logging.WARNING)
    app = mcp.streamable_http_app(stateless_http=True, json_response=True, host=config.HOST)
    inner_lifespan = app.router.lifespan_context

    @contextlib.asynccontextmanager
    async def lifespan(a):
        async with inner_lifespan(a) as state:
            try:
                yield state
            finally:
                await stdio_pool.shutdown()  # stop every upstream child on exit

    app.router.lifespan_context = lifespan
    served = PrefixMiddleware(app, config.BASE_PATH) if config.BASE_PATH else app
    print(f"MCP endpoint: {config.AUDIENCE}\nOAuth issuer: {config.ISSUER}\n"
          f"Base path:    {config.BASE_PATH or '/'}\n"
          f"Sign-in:      {config.CMS_LOGIN_URL + ' (CMS)' if cms.enabled() else config.ISSUER + '/oauth/login'}\n"
          f"Portal:       {config.ISSUER}/portal", flush=True)
    uvicorn.run(served, host=config.HOST, port=config.PORT, log_level="warning",
                proxy_headers=True, forwarded_allow_ips="127.0.0.1")


if __name__ == "__main__":
    main()
