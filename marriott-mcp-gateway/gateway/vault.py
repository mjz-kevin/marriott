"""Revocation store: per user a counter and the email the `sub` is tied to. No credentials.

Layout: {"users": {"<sub>": {"bind_ver": 3, "email": "a@b.com"}}}
Downstream credentials are never stored server-side: the user supplies them when issuing a
token and they live only inside that token, encrypted (creds.py). Bumping bind_ver
(`revoke`) invalidates every token issued before it. The email pins a `sub` to the first
person who proved that email, so nobody else can mint tokens under that name.
Swap for a shared DB / Redis in production; the gateway only calls bind_ver().
"""

import json
import os
import stat

from . import config

_KEEP = ("bind_ver", "email")


def _load() -> dict:
    if not config.VAULT_FILE.exists():
        return {"users": {}}
    mode = stat.S_IMODE(config.VAULT_FILE.stat().st_mode)
    if mode & 0o077:
        raise PermissionError(f"{config.VAULT_FILE} must be chmod 600 (is {oct(mode)})")
    return json.loads(config.VAULT_FILE.read_text())


def _save(data: dict) -> None:
    # Keep only whitelisted fields: this also scrubs credentials left by the old layout.
    clean = {"users": {s: {k: u[k] for k in _KEEP if k in u} for s, u in data.get("users", {}).items()}}
    config.HOME.mkdir(parents=True, exist_ok=True, mode=0o700)
    tmp = config.VAULT_FILE.with_suffix(".tmp")
    fd = os.open(tmp, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
    with os.fdopen(fd, "w") as f:
        json.dump(clean, f, indent=2)
    os.replace(tmp, config.VAULT_FILE)


def bind_ver(sub: str) -> int:
    return _load()["users"].get(sub, {}).get("bind_ver", 0)


def owner_email(sub: str) -> str:
    return _load()["users"].get(sub, {}).get("email", "")


def claim(sub: str, email: str) -> None:
    """Tie `sub` to `email` on first issue; refuse a different email later."""
    data = _load()
    user = data["users"].setdefault(sub, {"bind_ver": 0})
    have = (user.get("email") or "").lower()
    if have and have != email.lower():
        raise ValueError(f"user id '{sub}' already belongs to another email")
    user["email"] = email.lower()
    _save(data)


def revoke(sub: str) -> int:
    """Invalidate all tokens issued so far for `sub`."""
    data = _load()
    user = data["users"].setdefault(sub, {"bind_ver": 0})
    user["bind_ver"] = user.get("bind_ver", 0) + 1
    _save(data)
    return user["bind_ver"]


def scrub() -> None:
    """Rewrite the file without any legacy credentials (no-op if already clean)."""
    if config.VAULT_FILE.exists():
        _save(_load())
