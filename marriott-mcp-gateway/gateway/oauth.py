"""OAuth 2.1 authorization server for MCP clients (Cursor "Connect" button), per the MCP auth spec.

The SDK serves the standard endpoints (/.well-known/*, /register, /authorize, /token, /revoke)
and enforces PKCE, redirect_uri and client checks; this module supplies the gateway logic:

  /authorize  -> Provider.authorize parks the request, sends the browser to /oauth/login
  /oauth/login   the user enters their PATs; each is verified as theirs (issuance.authenticate)
              -> sealed into a one-time authorization code (memory, 5 min) -> back to the client
  /token      -> access token (1 h, aud=/mcp) + refresh token (aud=/token), both JWTs that carry
                 the sealed credentials, so nothing about the user is stored server-side
  refresh     -> new pair; the login lifetime is absolute (REFRESH_TTL), then sign in again
  /revoke     -> bumps bind_ver: every token of that user stops working

Prototype limits: pending logins, codes and spent refresh-token ids live in process memory
(single instance); in production move them to Redis and put Marriott SSO in front of the login.
"""

import json
import logging
import os
import secrets
import time
from pathlib import Path

from mcp.server.auth.provider import (
    AccessToken,
    AuthorizationCode,
    AuthorizationParams,
    AuthorizeError,
    RefreshToken,
    TokenError,
    construct_redirect_uri,
)
from mcp.shared.auth import OAuthClientInformationFull, OAuthToken
from starlette.requests import Request
from starlette.responses import FileResponse, JSONResponse, Response

from . import auth, config, creds, issuance, vault

log = logging.getLogger("mcpgw.oauth")
PENDING_TTL = 600   # user has 10 min to complete the login page
CODE_TTL = 300      # authorization code lifetime
_HERE = Path(__file__).parent


class GatewayCode(AuthorizationCode):
    email: str
    sealed: str
    bound: list[str]
    agent: str


class GatewayRefresh(RefreshToken):
    email: str
    sealed: str
    bound: list[str]
    agent: str
    session_exp: int
    jti: str


def _norm(url: str | None) -> str | None:
    return url.rstrip("/") if url else url


class Provider:
    def __init__(self) -> None:
        self._pending: dict[str, dict] = {}       # login txn -> {client, params, exp}
        self._codes: dict[str, GatewayCode] = {}  # one-time authorization codes
        self._spent: dict[str, int] = {}          # rotated refresh jti -> exp (reuse detection)
        self._clients = self._load_clients()

    # ------------------------------------------------------------ clients (RFC 7591 DCR)
    def _load_clients(self) -> dict[str, OAuthClientInformationFull]:
        if not config.CLIENTS_FILE.exists():
            return {}
        raw = json.loads(config.CLIENTS_FILE.read_text())
        return {k: OAuthClientInformationFull.model_validate(v) for k, v in raw.items()}

    def _save_clients(self) -> None:
        config.HOME.mkdir(parents=True, exist_ok=True, mode=0o700)
        tmp = config.CLIENTS_FILE.with_suffix(".tmp")
        fd = os.open(tmp, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
        with os.fdopen(fd, "w") as f:
            json.dump({k: json.loads(v.model_dump_json()) for k, v in self._clients.items()}, f, indent=2)
        os.replace(tmp, config.CLIENTS_FILE)

    async def get_client(self, client_id: str) -> OAuthClientInformationFull | None:
        return self._clients.get(client_id)

    async def register_client(self, client_info: OAuthClientInformationFull) -> None:
        self._clients[client_info.client_id] = client_info
        self._save_clients()
        log.info(json.dumps({"event": "register", "client_id": client_info.client_id,
                             "client_name": client_info.client_name,
                             "redirect_uris": [str(u) for u in client_info.redirect_uris or []]}))

    # ------------------------------------------------------------ authorize -> login page
    def _gc(self) -> None:
        now = time.time()
        for d in (self._pending,):
            for k in [k for k, v in d.items() if v["exp"] < now]:
                d.pop(k, None)
        for k in [k for k, v in self._codes.items() if v.expires_at < now]:
            self._codes.pop(k, None)
        for k in [k for k, exp in self._spent.items() if exp < now]:
            self._spent.pop(k, None)

    async def authorize(self, client: OAuthClientInformationFull, params: AuthorizationParams) -> str:
        if params.resource and _norm(params.resource) != _norm(config.AUDIENCE):
            raise AuthorizeError("invalid_target", f"this server only issues tokens for {config.AUDIENCE}")
        self._gc()
        txn = secrets.token_urlsafe(32)
        self._pending[txn] = {"client": client, "params": params, "exp": time.time() + PENDING_TTL}
        from . import cms  # CMS-hosted sign-in (employee SSO) when configured, else the built-in page
        if cms.enabled():
            return construct_redirect_uri(config.CMS_LOGIN_URL, txn=txn)
        return f"{config.ISSUER}/oauth/login?txn={txn}"

    def pending(self, txn: str) -> dict | None:
        self._gc()
        return self._pending.get(txn)

    def complete(self, txn: str, sub: str, email: str, bound: dict) -> str:
        """Login succeeded: mint a one-time code and return the client redirect URL."""
        p = self._pending.pop(txn, None)
        if p is None:
            raise KeyError("login request expired")
        client, params = p["client"], p["params"]
        code = secrets.token_urlsafe(32)  # 256 bits
        self._codes[code] = GatewayCode(
            code=code, scopes=params.scopes or [], expires_at=time.time() + CODE_TTL,
            client_id=client.client_id, code_challenge=params.code_challenge,
            redirect_uri=params.redirect_uri, redirect_uri_provided_explicitly=params.redirect_uri_provided_explicitly,
            resource=params.resource, subject=sub,
            email=email, sealed=creds.seal(sub, bound), bound=sorted(bound), agent=_agent(client),
        )
        log.info(json.dumps({"event": "login", "sub": sub, "client_id": client.client_id, "bound": sorted(bound)}))
        return construct_redirect_uri(str(params.redirect_uri), code=code, state=params.state)

    def deny(self, txn: str) -> str:
        p = self._pending.pop(txn, None)
        if p is None:
            raise KeyError("login request expired")
        return construct_redirect_uri(str(p["params"].redirect_uri), error="access_denied",
                                      error_description="user cancelled", state=p["params"].state)

    # ------------------------------------------------------------ token endpoint
    async def load_authorization_code(self, client: OAuthClientInformationFull, authorization_code: str):
        code = self._codes.get(authorization_code)
        return code if code and code.client_id == client.client_id else None

    def _pair(self, client_id: str, sub: str, email: str, sealed: str, bound: list[str], agent: str,
              scopes: list[str], session_exp: int) -> OAuthToken:
        now = int(time.time())
        extra = {"client_id": client_id, "scope": " ".join(scopes)}
        access = auth.mint(sub, email, sealed, bound, agent=agent, ttl=min(config.ACCESS_TTL, session_exp - now),
                           extra=extra)
        refresh = auth.mint(sub, email, sealed, bound, agent=agent, ttl=session_exp - now, typ="refresh",
                            extra={**extra, "session_exp": session_exp})
        return OAuthToken(access_token=access, token_type="Bearer", expires_in=min(config.ACCESS_TTL, session_exp - now),
                          refresh_token=refresh, scope=" ".join(scopes) or None)

    async def exchange_authorization_code(self, client: OAuthClientInformationFull, code: GatewayCode) -> OAuthToken:
        if self._codes.pop(code.code, None) is None:
            raise TokenError("invalid_grant", "authorization code already used")
        log.info(json.dumps({"event": "token", "grant": "authorization_code", "sub": code.subject,
                             "client_id": client.client_id}))
        return self._pair(client.client_id, code.subject, code.email, code.sealed, code.bound, code.agent,
                          code.scopes, int(time.time()) + config.REFRESH_TTL)

    async def load_refresh_token(self, client: OAuthClientInformationFull, refresh_token: str):
        c = auth.decode(refresh_token, "refresh")
        if c is None or c.get("client_id") != client.client_id:
            return None
        return GatewayRefresh(
            token=refresh_token, client_id=c["client_id"], scopes=c.get("scope", "").split() if c.get("scope") else [],
            expires_at=c["exp"], resource=config.AUDIENCE, subject=c["sub"],
            email=c.get("email", ""), sealed=c["creds"], bound=c.get("bound", []), agent=c["act"]["sub"],
            session_exp=c.get("session_exp", c["exp"]), jti=c["jti"],
        )

    async def exchange_refresh_token(self, client: OAuthClientInformationFull, refresh_token: GatewayRefresh,
                                     scopes: list[str]) -> OAuthToken:
        self._gc()
        if refresh_token.jti in self._spent:
            # OAuth 2.1 §4.3.1: a rotated refresh token was replayed -> assume theft, kill the family
            vault.revoke(refresh_token.subject)
            log.warning(json.dumps({"event": "refresh_reuse", "sub": refresh_token.subject}))
            raise TokenError("invalid_grant", "refresh token already used; all sessions revoked, sign in again")
        self._spent[refresh_token.jti] = refresh_token.expires_at or int(time.time()) + config.REFRESH_TTL
        return self._pair(client.client_id, refresh_token.subject, refresh_token.email, refresh_token.sealed,
                          refresh_token.bound, refresh_token.agent, scopes, refresh_token.session_exp)

    # ------------------------------------------------------------ resource server + revocation
    async def load_access_token(self, token: str) -> AccessToken | None:
        return await auth.PersonalTokenVerifier().verify_token(token)

    async def revoke_token(self, token: AccessToken | RefreshToken) -> None:
        if token.subject:
            vault.revoke(token.subject)
            log.info(json.dumps({"event": "revoke", "sub": token.subject, "via": "oauth"}))


def _agent(client: OAuthClientInformationFull) -> str:
    name = (client.client_name or "mcp-client").strip().lower().replace(" ", "-")
    return f"agent-{name}"[:64]


# ---------------------------------------------------------------- login page (custom routes)
def register(mcp, provider: Provider) -> None:
    from .portal import _body, _err  # same-origin + JSON checks shared with the portal

    async def page(req: Request) -> Response:
        if not provider.pending(req.query_params.get("txn", "")):
            return Response("登录请求已过期或无效，请回到 Cursor 重新点击 Connect。", status_code=400,
                            media_type="text/plain; charset=utf-8")
        return FileResponse(_HERE / "login.html", headers={
            "Cache-Control": "no-store", "X-Frame-Options": "DENY", "Referrer-Policy": "no-referrer",
            "Content-Security-Policy": "default-src 'self'; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'"})

    async def script(_: Request) -> Response:
        return FileResponse(_HERE / "login.js", media_type="text/javascript", headers={"Cache-Control": "no-store"})

    async def info(req: Request) -> Response:
        p = provider.pending(req.query_params.get("txn", ""))
        if not p:
            return _err("login request expired; start again from your MCP client", 404)
        client, params = p["client"], p["params"]
        return JSONResponse({"client_name": client.client_name or client.client_id,
                             "redirect": str(params.redirect_uri).split("?")[0],
                             "resource": config.AUDIENCE, "expires_in": int(p["exp"] - time.time())})

    async def submit(req: Request) -> Response:
        d = await _body(req)
        if isinstance(d, Response):
            return d
        txn = d.get("txn", "")
        if not provider.pending(txn):
            return _err("login request expired; start again from your MCP client", 404)
        if d.get("deny"):
            try:
                return JSONResponse({"redirect": provider.deny(txn)})
            except KeyError:
                return _err("login request expired; start again from your MCP client", 404)
        supplied = d.get("creds")
        if not isinstance(supplied, dict) or not supplied or any(b not in issuance.PROBE for b in supplied):
            return _err("add at least one valid tool credential")
        try:
            sub, email, bound, results = await issuance.authenticate(d.get("sub", ""), d.get("email", ""), supplied)
        except issuance.IssueError as e:
            return _err(str(e), 422, results=e.results)
        try:
            redirect = provider.complete(txn, sub, email, bound)
        except KeyError:
            return _err("login request expired; start again from your MCP client", 404)
        return JSONResponse({"redirect": redirect, "results": results, "bound": sorted(bound)},
                            headers={"Cache-Control": "no-store"})

    mcp.custom_route("/oauth/login", ["GET"], include_in_schema=False)(page)
    mcp.custom_route("/oauth/login.js", ["GET"], include_in_schema=False)(script)
    mcp.custom_route("/oauth/login/info", ["GET"], include_in_schema=False)(info)
    mcp.custom_route("/oauth/login/submit", ["POST"], include_in_schema=False)(submit)
