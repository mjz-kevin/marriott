"""CMS-hosted sign-in: the CMS authenticates the employee, the gateway issues the MCP tokens.

Flow (Cursor "Connect"):
  Cursor -> {ISSUER}/authorize -> Provider.authorize parks the request (txn) and redirects the
  browser to CMS_LOGIN_URL?txn=...  The CMS admin page requires a CMS session (Marriott SSO in
  prod), shows the request, collects the PATs, and its *server* calls:
      GET  /cms/api/txn?txn=...      what is being authorized (client, redirect, resource)
      POST /cms/api/complete         {txn, creds} -> PATs verified as the employee's -> one-time
                                      code -> {redirect} back to Cursor; or {txn, deny: true}
      GET  /cms/api/status           the employee's binding (for the CMS "MCP access" page)
      POST /cms/api/revoke           sign out every MCP session of the employee

Every call carries `Authorization: Bearer <assertion>`: an HS256 JWT signed by the CMS with the
shared CMS_TRUST_KEY - iss=cncms, aud=ISSUER, sub=<employee id>, email, purpose, txn, <=120 s,
single use (jti). The gateway never trusts identity sent by a browser: only the CMS server can
mint an assertion, and only after its own session check.
"""

import json
import logging
import stat
import time

import jwt
from starlette.requests import Request
from starlette.responses import JSONResponse, Response

from . import config, issuance, vault

log = logging.getLogger("mcpgw.cms")
MAX_AGE = 120
_seen: dict[str, float] = {}  # jti -> exp (replay protection; single instance)


def _key() -> bytes | None:
    p = config.CMS_TRUST_KEY_FILE
    if not p.exists():
        return None
    if stat.S_IMODE(p.stat().st_mode) & 0o077:
        raise PermissionError(f"{p} must be chmod 600")
    k = p.read_text().strip().encode()
    return k if len(k) >= 32 else None


def enabled() -> bool:
    return bool(config.CMS_LOGIN_URL) and _key() is not None


def _err(msg: str, status: int = 400, **extra) -> JSONResponse:
    return JSONResponse({"error": msg, **extra}, status_code=status, headers={"Cache-Control": "no-store"})


def _assertion(req: Request, purpose: str) -> dict | JSONResponse:
    key = _key()
    if key is None:
        return _err("CMS sign-in is not configured on the gateway", 503)
    h = req.headers.get("authorization", "")
    tok = h[7:].strip() if h.lower().startswith("bearer ") else ""
    try:
        c = jwt.decode(tok, key, algorithms=["HS256"], audience=config.ISSUER, issuer=config.CMS_ISSUER,
                       options={"require": ["exp", "iat", "jti", "sub", "purpose"]}, leeway=10)
    except jwt.PyJWTError as e:
        log.warning(json.dumps({"event": "cms_assertion_rejected", "error": type(e).__name__}))
        return _err("invalid CMS assertion", 401)
    now = time.time()
    if c["exp"] - c["iat"] > MAX_AGE:
        return _err("CMS assertion lifetime too long", 401)
    if c["purpose"] != purpose:
        return _err("CMS assertion purpose mismatch", 401)
    for j in [j for j, exp in _seen.items() if exp < now]:
        _seen.pop(j, None)
    if c["jti"] in _seen:
        return _err("CMS assertion replayed", 401)
    _seen[c["jti"]] = c["exp"] + 10
    return c


async def _json(req: Request) -> dict | JSONResponse:
    if not req.headers.get("content-type", "").startswith("application/json"):
        return _err("expected application/json", 415)
    try:
        d = json.loads(await req.body())
    except ValueError:
        return _err("invalid JSON")
    return d if isinstance(d, dict) else _err("expected a JSON object")


def register(mcp, provider) -> None:
    async def txn_info(req: Request) -> Response:
        c = _assertion(req, "txn")
        if isinstance(c, Response):
            return c
        txn = req.query_params.get("txn", "")
        if c.get("txn") != txn:
            return _err("assertion is not for this request", 401)
        p = provider.pending(txn)
        if not p:
            return _err("sign-in request expired; start again from your MCP client", 404)
        client, params = p["client"], p["params"]
        return JSONResponse({"client_name": client.client_name or client.client_id,
                             "redirect": str(params.redirect_uri).split("?")[0],
                             "resource": config.AUDIENCE, "expires_in": int(p["exp"] - time.time()),
                             "tools": {b: list(f) for b, f in issuance.FIELDS.items()}},
                            headers={"Cache-Control": "no-store"})

    async def complete(req: Request) -> Response:
        c = _assertion(req, "complete")
        if isinstance(c, Response):
            return c
        d = await _json(req)
        if isinstance(d, Response):
            return d
        txn = d.get("txn", "")
        if c.get("txn") != txn:
            return _err("assertion is not for this request", 401)
        if not provider.pending(txn):
            return _err("sign-in request expired; start again from your MCP client", 404)
        if d.get("deny"):
            try:
                return JSONResponse({"redirect": provider.deny(txn)})
            except KeyError:
                return _err("sign-in request expired; start again from your MCP client", 404)
        supplied = d.get("creds")
        if not isinstance(supplied, dict) or not supplied or any(b not in issuance.PROBE for b in supplied):
            return _err("add at least one valid tool credential")
        try:  # identity = the CMS-authenticated employee, never a value typed in the browser
            sub, email, bound, results = await issuance.authenticate(c["sub"], c.get("email", ""), supplied)
        except issuance.IssueError as e:
            return _err(str(e), 422, results=e.results)
        try:
            redirect = provider.complete(txn, sub, email, bound)
        except KeyError:
            return _err("sign-in request expired; start again from your MCP client", 404)
        log.info(json.dumps({"event": "cms_login", "sub": sub, "bound": sorted(bound)}))
        return JSONResponse({"redirect": redirect, "results": results, "bound": sorted(bound)},
                            headers={"Cache-Control": "no-store"})

    async def status(req: Request) -> Response:
        c = _assertion(req, "status")
        if isinstance(c, Response):
            return c
        return JSONResponse({"sub": c["sub"], "bind_ver": vault.bind_ver(c["sub"]),
                             "bound_email": vault.owner_email(c["sub"]) or None,
                             "mcp_url": config.AUDIENCE, "issuer": config.ISSUER,
                             "tools": {b: list(f) for b, f in issuance.FIELDS.items()}},
                            headers={"Cache-Control": "no-store"})

    async def revoke(req: Request) -> Response:
        c = _assertion(req, "revoke")
        if isinstance(c, Response):
            return c
        ver = vault.revoke(c["sub"])
        from . import stdio_pool
        stopped = stdio_pool.stop_user(c["sub"])
        log.info(json.dumps({"event": "revoke", "sub": c["sub"], "bind_ver": ver, "via": "cms", "stopped": stopped}))
        return JSONResponse({"ok": True, "bind_ver": ver, "stopped_processes": stopped})

    mcp.custom_route("/cms/api/txn", ["GET"], include_in_schema=False)(txn_info)
    mcp.custom_route("/cms/api/complete", ["POST"], include_in_schema=False)(complete)
    mcp.custom_route("/cms/api/status", ["GET"], include_in_schema=False)(status)
    mcp.custom_route("/cms/api/revoke", ["POST"], include_in_schema=False)(revoke)
