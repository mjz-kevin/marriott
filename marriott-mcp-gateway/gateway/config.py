"""Gateway settings. Override with environment variables; nothing secret lives here."""

import os
from pathlib import Path
from urllib.parse import urlparse

HOME = Path(os.environ.get("MCPGW_HOME", Path.home() / ".marriott-mcp-gateway"))
VAULT_FILE = HOME / "vault.json"          # prototype vault: 0600 file, never committed
KEY_FILE = HOME / "signing-key.pem"       # ES256 private key for personal tokens
PUB_FILE = HOME / "signing-key.pub.pem"
CREDS_KEY_FILE = HOME / "creds-key.bin"   # AES-256-GCM key: encrypts credentials carried in tokens
# Where the portal's "write to Cursor" button puts the token (project-level config by default).
CURSOR_MCP_JSON = Path(os.environ.get("MCPGW_CURSOR_MCP_JSON", Path(__file__).resolve().parent.parent / ".cursor" / "mcp.json"))

HOST = os.environ.get("MCPGW_HOST", "127.0.0.1")
PORT = int(os.environ.get("MCPGW_PORT", "8765"))
# The gateway is its own OAuth 2.1 authorization server, so the issuer is its public base URL
# (RFC 8414: https, or http on loopback for local use). When the gateway is mounted under a path
# of an existing domain (e.g. the CMS: https://dxp-dev.marriott.com.cn/mcp-gateway), the issuer
# carries that path and BASE_PATH below is derived from it.
ISSUER = os.environ.get("MCPGW_ISSUER", f"http://{HOST}:{PORT}").rstrip("/")
AUDIENCE = os.environ.get("MCPGW_AUDIENCE", f"{ISSUER}/mcp")
BASE_PATH = urlparse(ISSUER).path.rstrip("/")  # "" when served at the domain root

# CMS-hosted sign-in: /authorize sends the browser to this CMS admin page instead of the gateway's
# own /oauth/login. The CMS authenticates the employee (Marriott SSO in prod), collects the PATs and
# calls back /cms/api/* server-to-server with a short-lived assertion signed with CMS_TRUST_KEY.
CMS_LOGIN_URL = os.environ.get("MCPGW_CMS_LOGIN_URL", "")  # e.g. http://localhost:3000/admin/mcp-authorize
CMS_TRUST_KEY_FILE = HOME / "cms-trust.key"                 # shared HS256 secret (0600), same value as CMS env
CMS_ISSUER = os.environ.get("MCPGW_CMS_ISSUER", "cncms")

ACCESS_TTL = int(os.environ.get("MCPGW_ACCESS_TTL", "3600"))             # OAuth access token: 1 h
REFRESH_TTL = int(os.environ.get("MCPGW_REFRESH_TTL", str(30 * 86400)))  # login lifetime: 30 d, then sign in again
CLIENTS_FILE = HOME / "oauth-clients.json"  # dynamic client registrations (no user data)

GITHUB_API = os.environ.get("MCPGW_GITHUB_API", "https://git.marriott.com/api/v3")
ATLASSIAN_SITE = os.environ.get("MCPGW_ATLASSIAN_SITE", "https://marriottcloud.atlassian.net")
FIGMA_API = "https://api.figma.com/v1"
HARNESS_API = os.environ.get("MCPGW_HARNESS_API", "https://marriott.harness.io")

MAX_TEXT = int(os.environ.get("MCPGW_MAX_TEXT", "60000"))  # chars returned per tool call
