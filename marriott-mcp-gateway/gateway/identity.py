"""Caller identity inside a tool call."""

from dataclasses import dataclass

from mcp.server.auth.middleware.auth_context import get_access_token


@dataclass(frozen=True)
class Caller:
    sub: str
    email: str
    agent: str
    bound: tuple[str, ...]  # backends whose credentials this token carries


def caller() -> Caller:
    tok = get_access_token()
    if tok is None or not tok.subject:
        raise PermissionError("no authenticated caller")  # should never pass the SDK's bearer check
    c = tok.claims or {}
    return Caller(sub=tok.subject, email=c.get("email", ""), agent=c.get("act", {}).get("sub", ""),
                  bound=tuple(c.get("bound", [])))
