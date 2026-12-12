"""Downstream credentials carried inside the personal token, encrypted so only the gateway can read them.

Token claim `creds` = base64url(nonce || AES-256-GCM(json {backend: credential})), AAD = sub.
ES256 signing proves the token is ours; encryption keeps the PATs unreadable to whoever merely
holds the token (Cursor's mcp.json, logs, proxies). Plaintext exists only inside a tool call.
"""

import base64
import json
import os
import stat
from collections.abc import Iterator
from contextlib import contextmanager
from contextvars import ContextVar

from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from mcp.server.auth.middleware.auth_context import get_access_token

from . import config

_NONCE = 12
_override: ContextVar[dict | None] = ContextVar("mcpgw_creds_override", default=None)


class NotBound(Exception):
    def __init__(self, backend: str):
        super().__init__(f"{backend} is not in your token; issue a new token that includes it (bind.py issue)")
        self.backend = backend


def _key() -> bytes:
    path = config.CREDS_KEY_FILE
    if not path.exists():
        config.HOME.mkdir(parents=True, exist_ok=True, mode=0o700)
        try:
            fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
            with os.fdopen(fd, "wb") as f:
                f.write(AESGCM.generate_key(bit_length=256))
        except FileExistsError:
            pass  # created concurrently
    if stat.S_IMODE(path.stat().st_mode) & 0o077:
        raise PermissionError(f"{path} must be chmod 600")
    return path.read_bytes()


def seal(sub: str, creds: dict) -> str:
    nonce = os.urandom(_NONCE)
    ct = AESGCM(_key()).encrypt(nonce, json.dumps(creds, separators=(",", ":")).encode(), sub.encode())
    return base64.urlsafe_b64encode(nonce + ct).decode().rstrip("=")


def unseal(sub: str, blob: str) -> dict:
    """Raises on a wrong key, a different sub, or any tampering (cryptography.exceptions.InvalidTag)."""
    raw = base64.urlsafe_b64decode(blob + "=" * (-len(blob) % 4))
    return json.loads(AESGCM(_key()).decrypt(raw[:_NONCE], raw[_NONCE:], sub.encode()))


@contextmanager
def use(creds: dict) -> Iterator[None]:
    """Supply credentials outside a request (bind.py probes a candidate credential before storing it)."""
    t = _override.set(creds)
    try:
        yield
    finally:
        _override.reset(t)


def get(backend: str) -> dict:
    """Credential for `backend`, decrypted from the current caller's token."""
    creds = _override.get()
    if creds is None:
        tok = get_access_token()
        if tok is None or not tok.subject:
            raise PermissionError("no authenticated caller")
        blob = (tok.claims or {}).get("creds")
        creds = unseal(tok.subject, blob) if blob else {}
    if backend not in creds:
        raise NotBound(backend)
    return creds[backend]
