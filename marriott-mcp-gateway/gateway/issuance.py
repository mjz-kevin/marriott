"""Token issuance shared by the CLI (bind.py) and the web portal (portal.py).

The user supplies credentials -> each is probed against that system's "who am I" ->
only credentials that really belong to the user are sealed into the token. Nothing is stored.
"""

import asyncio
import re
import time

from . import auth, creds, vault
from .backends import atlassian, figma, github, harness

PROBE = {
    "github": github.whoami,
    "atlassian": atlassian.jira_whoami,
    "harness": harness.whoami,
    "figma": figma.whoami,
}
FIELDS = {
    "github": ("token",),
    "atlassian": ("email", "api_token"),
    "harness": ("account_id", "api_key"),
    "figma": ("token",),
}
SUB_RE = re.compile(r"^[A-Za-z0-9._-]{2,64}$")
EMAIL_RE = re.compile(r"^[^@\s]+@[^@\s]+\.[^@\s]+$")


class IssueError(Exception):
    def __init__(self, msg: str, results: dict | None = None):
        super().__init__(msg)
        self.results = results or {}


def normalize(backend: str, raw: dict) -> dict:
    if backend not in FIELDS:
        raise ValueError(f"unknown tool {backend}")
    if not isinstance(raw, dict):
        raise ValueError("credential must be an object")
    out = {}
    for f in FIELDS[backend]:
        v = raw.get(f)
        if not isinstance(v, str) or not v.strip() or len(v) > 4096:
            raise ValueError(f"missing {f}")
        out[f] = v.strip()
    return out


async def verify(backend: str, cred: dict, email: str, strict: bool = False) -> dict:
    """Probe as that user with the supplied credential; ValueError unless it is really theirs."""
    try:
        with creds.use({backend: cred}):
            who = await PROBE[backend]("")
    except Exception as e:
        raise ValueError(f"rejected: {type(e).__name__}: {str(e)[:200]}") from None
    seen = (who.get("email") or "").lower()
    if email and seen and seen != email.lower():
        raise ValueError(f"belongs to another account (***@{seen.split('@')[-1]}), not you")
    if email and not seen and strict:
        raise ValueError("cannot read the account email to confirm ownership")
    return who


async def verify_all(supplied: dict, email: str, strict: bool = False) -> tuple[dict, dict]:
    """-> (bound {backend: cred}, results {backend: {ok, as|error}}), probes run in parallel."""

    async def one(b, raw):
        try:
            cred = normalize(b, raw)
            return b, cred, {"ok": True, "as": await verify(b, cred, email, strict)}
        except ValueError as e:
            return b, None, {"ok": False, "error": str(e)}

    bound, results = {}, {}
    for b, cred, res in await asyncio.gather(*(one(b, r) for b, r in supplied.items())):
        results[b] = res
        if cred:
            bound[b] = cred
    return bound, results


async def authenticate(sub: str, email: str, supplied: dict, strict: bool = False) -> tuple[str, str, dict, dict]:
    """Verify the user owns the credentials and the `sub`. -> (sub, email, bound, results)."""
    sub, email = (sub or "").strip(), (email or "").strip().lower()
    if not SUB_RE.fullmatch(sub):
        raise IssueError("user id must be 2-64 chars of letters, digits, . _ -")
    if not EMAIL_RE.fullmatch(email):
        raise IssueError("a valid email is required")
    bound, results = await verify_all(supplied, email, strict)
    if not bound:
        raise IssueError("no verified credentials", results)
    if not any((r["as"].get("email") or "").lower() == email for r in results.values() if r["ok"]):
        raise IssueError(f"none of the verified tools reports {email}; include Atlassian or Harness "
                         "so the email can be confirmed", results)
    try:
        vault.claim(sub, email)
    except ValueError as e:
        raise IssueError(str(e), results) from None
    vault.scrub()
    return sub, email, bound, results


async def issue(sub: str, email: str, supplied: dict, days: int = 30, strict: bool = False) -> dict:
    days = max(1, min(int(days), 90))
    sub, email, bound, results = await authenticate(sub, email, supplied, strict)
    token = auth.issue(sub, email, bound, days=days)
    return {"token": token, "sub": sub, "email": email, "bound": sorted(bound),
            "results": results, "exp": int(time.time()) + days * 86400}
