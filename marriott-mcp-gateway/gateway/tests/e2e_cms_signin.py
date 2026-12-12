"""End-to-end check of CMS-hosted MCP sign-in, driven like Cursor would.

  MCPGW_E2E_BASE=http://localhost:3000 .venv/bin/python -m gateway.tests.e2e_cms_signin

Steps: discovery via WWW-Authenticate -> dynamic client registration -> /authorize (PKCE) ->
redirected to the CMS page -> sign in to the CMS (local account) -> CMS /api/mcp-access/complete
with the Harness credential read from an mcp.json -> back to the client redirect with a code ->
/token -> tools/list + harness__harness_list through the CMS-published /mcp endpoint.
"""

import asyncio
import base64
import hashlib
import json
import os
import secrets
import sys
from pathlib import Path
from urllib.parse import parse_qs, urlparse

import httpx2

BASE = os.environ.get("MCPGW_E2E_BASE", "http://localhost:3000")
CMS_EMAIL = os.environ.get("MCPGW_E2E_EMAIL", "kevin.meng2@marriott-sp.com")
CMS_PASSWORD = os.environ.get("MCPGW_E2E_PASSWORD", "cncms_dev_password")
MCP_JSON = Path(os.environ.get("MCPGW_E2E_MCP_JSON", "/Users/kmeng673/marriott/ai-sdlc/.cursor/mcp.json"))
REDIRECT = "http://127.0.0.1:53682/callback"  # never listened on: we read the code from Location


def step(n, msg):
    print(f"[{n}] {msg}", flush=True)


async def main() -> int:
    h = json.loads(MCP_JSON.read_text())["mcpServers"]["harness"]["env"]
    harness = {"account_id": h["HARNESS_ACCOUNT_ID"], "api_key": h["HARNESS_API_KEY"]}
    async with httpx2.AsyncClient(timeout=120, follow_redirects=False, trust_env=False) as c:
        r = await c.post(f"{BASE}/mcp-gateway/mcp", json={"jsonrpc": "2.0", "id": 1, "method": "ping"},
                         headers={"Accept": "application/json, text/event-stream"})
        wa = r.headers.get("www-authenticate", "")
        prm_url = wa.split('resource_metadata="', 1)[1].split('"', 1)[0]
        step(1, f"unauthenticated /mcp -> {r.status_code}, resource_metadata={prm_url}")

        prm = (await c.get(prm_url)).json()
        issuer = prm["authorization_servers"][0]
        u = urlparse(issuer)
        asm = (await c.get(f"{u.scheme}://{u.netloc}/.well-known/oauth-authorization-server{u.path}")).json()
        step(2, f"issuer={asm['issuer']} authorize={asm['authorization_endpoint']}")

        reg = (await c.post(asm["registration_endpoint"], json={
            "client_name": "E2E Cursor", "redirect_uris": [REDIRECT], "grant_types": ["authorization_code", "refresh_token"],
            "response_types": ["code"], "token_endpoint_auth_method": "none"})).json()
        cid = reg["client_id"]
        step(3, f"registered client {cid}")

        verifier = secrets.token_urlsafe(48)
        challenge = base64.urlsafe_b64encode(hashlib.sha256(verifier.encode()).digest()).decode().rstrip("=")
        state = secrets.token_urlsafe(16)
        r = await c.get(asm["authorization_endpoint"], params={
            "response_type": "code", "client_id": cid, "redirect_uri": REDIRECT, "code_challenge": challenge,
            "code_challenge_method": "S256", "state": state, "resource": prm["resource"]})
        login_url = r.headers["location"]
        txn = parse_qs(urlparse(login_url).query)["txn"][0]
        step(4, f"/authorize -> {r.status_code} {login_url.split('?')[0]}")

        r = await c.post(f"{BASE}/api/users/login", json={"email": CMS_EMAIL, "password": CMS_PASSWORD})
        if r.status_code != 200:
            print("CMS login failed", r.status_code, r.text[:200]); return 1
        # Payload sends `HttpOnly=true` (non-standard) which Python's cookie jar drops; browsers keep it.
        c.headers["Cookie"] = f"payload-token={r.json()['token']}"
        c.headers["Origin"] = BASE  # browsers always send it; Payload's CSRF check requires it for cookie auth
        step(5, f"CMS login as {CMS_EMAIL}: {r.status_code}")

        r = await c.get(f"{BASE}/api/mcp-access/txn", params={"txn": txn})
        step(6, f"CMS sees request: {r.status_code} {r.json().get('client_name')}")

        r = await c.post(f"{BASE}/api/mcp-access/complete", json={"txn": txn, "creds": {"harness": harness}})
        d = r.json()
        if r.status_code != 200:
            print("complete failed", r.status_code, json.dumps(d)[:400]); return 1
        back = urlparse(d["redirect"])
        q = parse_qs(back.query)
        assert q["state"][0] == state, "state mismatch"
        step(7, f"authorized {d['bound']} as {d['results']['harness']['as'].get('email','?').split('@')[-1]} -> code returned")

        tok = (await c.post(asm["token_endpoint"], data={
            "grant_type": "authorization_code", "code": q["code"][0], "redirect_uri": REDIRECT,
            "client_id": cid, "code_verifier": verifier, "resource": prm["resource"]})).json()
        at = tok["access_token"]
        claims = json.loads(base64.urlsafe_b64decode(at.split(".")[1] + "=="))
        step(8, f"token: sub={claims['sub']} aud={claims['aud']} act={claims['act']['sub']} bound={claims['bound']}")

        hdr = {"Authorization": f"Bearer {at}", "Accept": "application/json, text/event-stream"}
        c.headers.pop("Cookie", None)  # the MCP endpoint must work with the bearer token alone
        c.headers.pop("Origin", None)
        init = await c.post(f"{BASE}/mcp-gateway/mcp", headers=hdr, json={"jsonrpc": "2.0", "id": 1, "method": "initialize",
            "params": {"protocolVersion": "2025-06-18", "capabilities": {}, "clientInfo": {"name": "e2e", "version": "1"}}})
        proto = init.json()["result"]["protocolVersion"]
        hdr["MCP-Protocol-Version"] = proto
        tools = (await c.post(f"{BASE}/mcp-gateway/mcp", headers=hdr,
                              json={"jsonrpc": "2.0", "id": 2, "method": "tools/list"})).json()["result"]["tools"]
        hn = [t["name"] for t in tools if t["name"].startswith("harness__")]
        step(9, f"tools/list via CMS: {len(tools)} tools, {len(hn)} official harness tools")

        res = (await c.post(f"{BASE}/mcp-gateway/mcp", headers=hdr, json={"jsonrpc": "2.0", "id": 3, "method": "tools/call",
            "params": {"name": "harness__harness_list", "arguments": {"resource_type": "organization", "size": 3}}})).json()
        txt = res["result"]["content"][0]["text"] if "result" in res else json.dumps(res)
        step(10, f"harness__harness_list -> {'ERROR ' if res.get('result', {}).get('isError') else ''}{txt[:160]}")
    return 0


if __name__ == "__main__":
    sys.exit(asyncio.run(main()))
