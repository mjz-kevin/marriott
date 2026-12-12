"""Web portal (prototype): enter each tool's PAT -> verified -> sealed into a personal token ->
written to Cursor's mcp.json -> the page then calls /mcp with that token to prove it works.

Served by the gateway itself, unauthenticated (it is where you GET a token), so:
  * localhost only, and every POST must come from this page (Origin check, JSON body);
  * credentials are used for the probe and sealed into the token, never stored or logged;
  * install / revoke act only on the token presented, i.e. on your own account.
In production this sits behind Marriott SSO and `sub` / email come from the SSO session.
"""

import json
import logging
import os
from pathlib import Path

from starlette.requests import Request
from starlette.responses import FileResponse, JSONResponse, Response

from . import config, issuance, vault
from .auth import PersonalTokenVerifier

log = logging.getLogger("mcpgw.portal")
_HTML = Path(__file__).with_name("portal.html")
_JS = Path(__file__).with_name("portal.js")
_verifier = PersonalTokenVerifier()
MCP_SERVER_NAME = "marriott-mcp"


def _err(msg: str, status: int = 400, **extra) -> JSONResponse:
    return JSONResponse({"error": msg, **extra}, status_code=status)


def _same_origin(req: Request) -> bool:
    origin = req.headers.get("origin")
    host = req.headers.get("host", "")
    return origin is None or origin in (f"http://{host}", f"https://{host}")


async def _body(req: Request) -> dict | JSONResponse:
    if not _same_origin(req):
        return _err("cross-origin request refused", 403)
    if not req.headers.get("content-type", "").startswith("application/json"):
        return _err("expected application/json", 415)
    try:
        d = json.loads(await req.body())
    except ValueError:
        return _err("invalid JSON")
    return d if isinstance(d, dict) else _err("expected a JSON object")


def _supplied(d: dict) -> dict | JSONResponse:
    c = d.get("creds")
    if not isinstance(c, dict) or not c:
        return _err("add at least one tool credential")
    if bad := [b for b in c if b not in issuance.PROBE]:
        return _err(f"unknown tool(s): {', '.join(bad)}")
    return c


async def _bearer(req: Request):
    auth = req.headers.get("authorization", "")
    tok = auth[7:].strip() if auth.lower().startswith("bearer ") else ""
    return await _verifier.verify_token(tok) if tok else None


# ------------------------------------------------------------------ handlers
async def page(_: Request) -> Response:
    return FileResponse(_HTML, headers={
        "Cache-Control": "no-store", "X-Frame-Options": "DENY", "Referrer-Policy": "no-referrer",
        "Content-Security-Policy": "default-src 'self'; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'"})


async def script(_: Request) -> Response:
    return FileResponse(_JS, media_type="text/javascript", headers={"Cache-Control": "no-store"})


async def config_info(_: Request) -> Response:
    return JSONResponse({"mcp_url": config.AUDIENCE, "server_name": MCP_SERVER_NAME,
                         "cursor_mcp_json": str(config.CURSOR_MCP_JSON),
                         "tools": {b: list(f) for b, f in issuance.FIELDS.items()}})


async def verify(req: Request) -> Response:
    d = await _body(req)
    if isinstance(d, Response):
        return d
    c = _supplied(d)
    if isinstance(c, Response):
        return c
    _, results = await issuance.verify_all(c, (d.get("email") or "").strip(), bool(d.get("strict")))
    return JSONResponse({"results": results})


async def issue(req: Request) -> Response:
    d = await _body(req)
    if isinstance(d, Response):
        return d
    c = _supplied(d)
    if isinstance(c, Response):
        return c
    try:
        r = await issuance.issue(d.get("sub", ""), d.get("email", ""), c,
                                 days=d.get("days", 30), strict=bool(d.get("strict")))
    except issuance.IssueError as e:
        return _err(str(e), 422, results=e.results)
    except (TypeError, ValueError) as e:
        return _err(str(e))
    log.info(json.dumps({"event": "issue", "sub": r["sub"], "bound": r["bound"]}))
    r["mcp_json"] = {"mcpServers": {MCP_SERVER_NAME: {
        "url": config.AUDIENCE, "headers": {"Authorization": f"Bearer {r['token']}"}}}}
    return JSONResponse(r, headers={"Cache-Control": "no-store"})


async def install(req: Request) -> Response:
    """Merge this token into Cursor's mcp.json (keeps every other server entry)."""
    d = await _body(req)
    if isinstance(d, Response):
        return d
    at = await _bearer(req)
    if at is None:
        return _err("token invalid or revoked", 401)
    path = config.CURSOR_MCP_JSON
    try:
        cur = json.loads(path.read_text()) if path.exists() else {}
    except ValueError:
        return _err(f"{path} is not valid JSON; fix or remove it first", 409)
    cur.setdefault("mcpServers", {})[MCP_SERVER_NAME] = {
        "url": config.AUDIENCE, "headers": {"Authorization": f"Bearer {at.token}"}}
    path.parent.mkdir(parents=True, exist_ok=True)
    tmp = path.with_suffix(".tmp")
    fd = os.open(tmp, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
    with os.fdopen(fd, "w") as f:
        json.dump(cur, f, indent=2)
    os.replace(tmp, path)
    log.info(json.dumps({"event": "install", "sub": at.subject, "path": str(path)}))
    return JSONResponse({"ok": True, "path": str(path)})


async def revoke(req: Request) -> Response:
    d = await _body(req)
    if isinstance(d, Response):
        return d
    at = await _bearer(req)
    if at is None:
        return _err("token invalid or already revoked", 401)
    ver = vault.revoke(at.subject)
    log.info(json.dumps({"event": "revoke", "sub": at.subject, "bind_ver": ver}))
    return JSONResponse({"ok": True, "sub": at.subject, "bind_ver": ver})


def register(mcp) -> None:
    mcp.custom_route("/portal", ["GET"], include_in_schema=False)(page)
    mcp.custom_route("/portal/app.js", ["GET"], include_in_schema=False)(script)
    mcp.custom_route("/portal/api/config", ["GET"], include_in_schema=False)(config_info)
    mcp.custom_route("/portal/api/verify", ["POST"], include_in_schema=False)(verify)
    mcp.custom_route("/portal/api/issue", ["POST"], include_in_schema=False)(issue)
    mcp.custom_route("/portal/api/install", ["POST"], include_in_schema=False)(install)
    mcp.custom_route("/portal/api/revoke", ["POST"], include_in_schema=False)(revoke)
