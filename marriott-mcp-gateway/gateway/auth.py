"""Personal token: issue (portal / OAuth) and verify (gateway side).

The token proves who the caller is AND carries that caller's downstream credentials,
AES-GCM encrypted with a key only the gateway holds (see creds.py). The user supplies the
credentials at issue time; nothing is stored server-side except the `bind_ver` revocation
counter (vault.py). At call time the gateway decrypts them from the token.

Two token types, both ES256 JWTs carrying the same sealed credentials:
  access  (aud = the MCP endpoint)        - sent on every /mcp request
  refresh (aud = the authorization server) - only accepted by POST /token (oauth.py)
The audiences differ so a refresh token can never be used as a bearer token, and vice versa.
"""

import time
import uuid

import jwt
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric import ec
from mcp.server.auth.provider import AccessToken

from . import config, creds, vault

REFRESH_AUD = config.ISSUER.rstrip("/") + "/token"


def ensure_keys() -> None:
    if config.KEY_FILE.exists():
        return
    config.HOME.mkdir(parents=True, exist_ok=True, mode=0o700)
    key = ec.generate_private_key(ec.SECP256R1())
    pem = key.private_bytes(
        serialization.Encoding.PEM,
        serialization.PrivateFormat.PKCS8,
        serialization.NoEncryption(),
    )
    config.KEY_FILE.write_bytes(pem)
    config.KEY_FILE.chmod(0o600)
    config.PUB_FILE.write_bytes(
        key.public_key().public_bytes(
            serialization.Encoding.PEM, serialization.PublicFormat.SubjectPublicKeyInfo
        )
    )


def mint(sub: str, email: str, sealed: str, bound: list[str], *, agent: str, ttl: int,
         typ: str = "access", extra: dict | None = None) -> str:
    """Sign a token around an already-sealed credential blob (see creds.seal)."""
    ensure_keys()
    now = int(time.time())
    claims = {
        "iss": config.ISSUER,
        "aud": config.AUDIENCE if typ == "access" else REFRESH_AUD,
        "typ": typ,
        "sub": sub,
        "email": email,
        "agent_owner": sub,
        "act": {"sub": agent, "sub_profile": "ai_agent"},
        "client_profile": "ai_agent",
        "bind_ver": vault.bind_ver(sub),
        "bound": sorted(bound),   # names only, safe to read
        "creds": sealed,          # encrypted, gateway-only
        "iat": now,
        "exp": now + ttl,
        "jti": str(uuid.uuid4()),
        **(extra or {}),
    }
    return jwt.encode(claims, config.KEY_FILE.read_bytes(), algorithm="ES256")


def issue(sub: str, email: str, bound: dict, agent: str = "agent-cursor", days: int = 30) -> str:
    """Long-lived access token for the portal / CLI (manual paste). `bound` is already verified."""
    if not bound:
        raise ValueError("no credentials to put in the token")
    return mint(sub, email, creds.seal(sub, bound), list(bound), agent=agent, ttl=days * 86400)


def decode(token: str, typ: str) -> dict | None:
    """Verify signature, issuer, audience, expiry, owner, revocation and that creds decrypt."""
    ensure_keys()
    try:
        c = jwt.decode(
            token,
            config.PUB_FILE.read_bytes(),
            algorithms=["ES256"],
            audience=config.AUDIENCE if typ == "access" else REFRESH_AUD,
            issuer=config.ISSUER,
            options={"require": ["exp", "sub", "aud", "iss"]},
        )
    except jwt.PyJWTError:
        return None
    if c.get("typ", "access") != typ or c.get("agent_owner") != c["sub"]:
        return None
    if c.get("bind_ver", 0) < vault.bind_ver(c["sub"]):
        return None  # revoked after this token was issued
    try:
        creds.unseal(c["sub"], c.get("creds", ""))  # wrong key / tampered -> reject
    except Exception:
        return None
    return c


class PersonalTokenVerifier:
    """Bearer check for /mcp (used directly by the portal, and via oauth.Provider by the SDK)."""

    def __init__(self) -> None:
        ensure_keys()

    async def verify_token(self, token: str) -> AccessToken | None:
        c = decode(token, "access")
        if c is None:
            return None
        return AccessToken(
            token=token,
            client_id=c.get("client_id") or c["act"]["sub"],
            scopes=c.get("scope", "").split() if c.get("scope") else [],
            expires_at=c["exp"],
            resource=config.AUDIENCE,
            subject=c["sub"],
            claims=c,
        )
