"""Shared HTTPS client: OS trust store (corporate CAs for GHES), no secret logging."""

import ssl

import httpx
import truststore

from . import config

_ctx = truststore.SSLContext(ssl.PROTOCOL_TLS_CLIENT)
_client: httpx.AsyncClient | None = None


class DownstreamError(Exception):
    def __init__(self, backend: str, status: int, detail: str):
        hint = {
            401: "credential rejected - rebind this tool",
            403: "permission denied for this user",
            404: "not found or no access",
        }.get(status, "")
        super().__init__(f"{backend} HTTP {status}{' (' + hint + ')' if hint else ''}: {detail[:300]}")
        self.status = status


def client() -> httpx.AsyncClient:
    global _client
    if _client is None:
        _client = httpx.AsyncClient(verify=_ctx, timeout=httpx.Timeout(60, connect=15))
    return _client


async def request(backend: str, method: str, url: str, **kw) -> httpx.Response:
    r = await client().request(method, url, **kw)
    if r.status_code >= 400:
        raise DownstreamError(backend, r.status_code, r.text)
    return r


def clip(text: str) -> str:
    if len(text) <= config.MAX_TEXT:
        return text
    return text[: config.MAX_TEXT] + f"\n...[truncated, {len(text) - config.MAX_TEXT} more chars]"
