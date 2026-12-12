"""Serve the gateway under a path of an existing domain (e.g. https://dxp-dev.marriott.com.cn/mcp-gateway).

The CMS (or any front proxy) forwards these public paths unchanged to the gateway:
  {BASE}/...                                        -> /...            (MCP, OAuth endpoints, pages)
  /.well-known/oauth-authorization-server{BASE}     -> AS metadata     (RFC 8414 path insertion)
  /.well-known/openid-configuration{BASE}           -> AS metadata     (MCP spec fallback order)
  {BASE}/.well-known/openid-configuration           -> AS metadata     (OIDC path appending)
  /.well-known/oauth-protected-resource{BASE}/mcp   -> unchanged       (SDK registers it at that path)

Only well-known paths *suffixed* with BASE are claimed, so the host's own root /.well-known/*
stays with the CMS. With BASE = "" (served at a domain root) this is a no-op.
"""

AS_METADATA = "/.well-known/oauth-authorization-server"


class PrefixMiddleware:
    def __init__(self, app, base: str):
        self.app, self.base = app, base.rstrip("/")

    def _map(self, path: str) -> str:
        b = self.base
        if not b:
            return path
        if path in (f"{AS_METADATA}{b}", f"/.well-known/openid-configuration{b}",
                    f"{b}/.well-known/openid-configuration"):
            return AS_METADATA
        if path == b or path.startswith(b + "/"):
            return path[len(b):] or "/"
        return path

    async def __call__(self, scope, receive, send):
        if scope["type"] in ("http", "websocket"):
            new = self._map(scope["path"])
            if new != scope["path"]:
                scope = {**scope, "path": new, "raw_path": new.encode()}
        await self.app(scope, receive, send)
