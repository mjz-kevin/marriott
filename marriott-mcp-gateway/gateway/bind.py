"""CLI twin of the web portal (/portal): supply each tool's credential, it is verified, then sealed
(encrypted) into the one personal token. Nothing is stored server-side except a revocation counter.

  uv run python -m gateway.bind issue --sub kmeng673 --email you@marriott.com --out token.txt
        # asks which tools to include and prompts for each credential (hidden input)
  uv run python -m gateway.bind issue --sub kmeng673 --email you@marriott.com --tools atlassian,harness --out token.txt
  uv run python -m gateway.bind issue --sub kmeng673 --email you@marriott.com --mcp-json PATH --out token.txt
  uv run python -m gateway.bind revoke --sub kmeng673     # invalidate every token issued so far
  uv run python -m gateway.bind status --sub kmeng673

Every credential is checked against the system's "who am I" endpoint, and the email it reports
must match --email (so nobody can seal someone else's PAT into their token).
To add, change or drop a tool: issue a new token (and `revoke` if the old one must stop working).
Credentials are never printed or written to disk.
"""

import argparse
import asyncio
import json
import os
import sys
from getpass import getpass
from pathlib import Path

from . import config, issuance, vault

PROBE = issuance.PROBE


def _ask(prompt: str) -> str:
    """Prompt on stderr so stdout stays clean for the token."""
    sys.stderr.write(prompt)
    sys.stderr.flush()
    return sys.stdin.readline().strip()


def _prompt(backend: str) -> dict:
    if backend == "github":
        return {"token": getpass("  GHES personal access token: ")}
    if backend == "figma":
        return {"token": getpass("  Figma personal access token: ")}
    if backend == "atlassian":
        return {"email": _ask("  Atlassian email: "), "api_token": getpass("  Atlassian API token: ")}
    if backend == "harness":
        return {"account_id": _ask("  Harness account id: "), "api_key": getpass("  Harness API key: ")}
    raise SystemExit(f"unknown backend {backend}")


def _from_mcp_json(path: Path) -> dict:
    d = json.loads(path.read_text())
    s = d.get("mcpServers", {})
    out = {}
    if (t := s.get("marriott-github", {}).get("env", {}).get("GITHUB_TOKEN")):
        out["github"] = {"token": t}
    if (t := s.get("figma", {}).get("env", {}).get("FIGMA_API_KEY")):
        out["figma"] = {"token": t}
    h = s.get("harness", {}).get("env", {})
    if h.get("HARNESS_API_KEY") and h.get("HARNESS_ACCOUNT_ID"):
        out["harness"] = {"api_key": h["HARNESS_API_KEY"], "account_id": h["HARNESS_ACCOUNT_ID"]}
    cr = d.get("confluenceRest", {})
    if cr.get("email") and cr.get("api_token"):
        out["atlassian"] = {"email": cr["email"], "api_token": cr["api_token"]}
    return out


def _collect(a) -> dict:
    wanted = [t.strip() for t in a.tools.split(",") if t.strip()] if a.tools else None
    if wanted and (bad := set(wanted) - set(PROBE)):
        raise SystemExit(f"unknown tool(s): {', '.join(sorted(bad))}; choose from {', '.join(PROBE)}")
    if a.mcp_json:
        found = _from_mcp_json(a.mcp_json)
        return {b: c for b, c in found.items() if not wanted or b in wanted}
    out = {}
    for b in wanted or PROBE:
        if wanted or _ask(f"Include {b}? [y/N] ").lower() in ("y", "yes"):
            if wanted:
                sys.stderr.write(f"{b}:\n")
            out[b] = _prompt(b)
    return out


def _mask(who: dict) -> dict:
    """Print-safe: keep the domain of e-mails only."""
    return {k: (("***@" + v.split("@", 1)[1]) if isinstance(v, str) and "@" in v else v) for k, v in who.items()}


def _write_token(path: Path, token: str) -> None:
    fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
    with os.fdopen(fd, "w") as f:
        f.write(token + "\n")
    path.chmod(0o600)


async def main(argv=None) -> None:
    ap = argparse.ArgumentParser(prog="bind")
    sp = ap.add_subparsers(dest="cmd", required=True)
    p = sp.add_parser("issue", help="verify credentials you supply and seal them into a new token")
    p.add_argument("--sub", required=True)
    p.add_argument("--email", required=True)
    p.add_argument("--tools", default="", help=f"comma list from {','.join(PROBE)}; default: ask")
    p.add_argument("--mcp-json", type=Path, help="read credentials from an existing mcp.json instead of prompting")
    p.add_argument("--strict", action="store_true", help="refuse when the account email is hidden")
    p.add_argument("--days", type=int, default=30)
    p.add_argument("--out", type=Path, help="write the token here (chmod 600) instead of stdout")
    for name in ("revoke", "status"):
        sp.add_parser(name).add_argument("--sub", required=True)
    a = ap.parse_args(argv)

    if a.cmd == "revoke":
        print(f"bind_ver -> {vault.revoke(a.sub)}; every earlier token for {a.sub} is now rejected")
        return
    if a.cmd == "status":
        print(json.dumps({"sub": a.sub, "bind_ver": vault.bind_ver(a.sub), "email": vault.owner_email(a.sub),
                          "vault": str(config.VAULT_FILE)}, indent=2))
        return

    try:
        r = await issuance.issue(a.sub, a.email, _collect(a), days=a.days, strict=a.strict)
        results = r["results"]
    except issuance.IssueError as e:
        results, r = e.results, None
        err = str(e)
    for b, res in results.items():
        sys.stderr.write(f"[{b}] verified as {_mask(res['as'])}\n" if res["ok"] else f"[{b}] {res['error']}; left out\n")
    if r is None:
        raise SystemExit(err)
    if a.out:
        _write_token(a.out, r["token"])
        sys.stderr.write(f"token with {', '.join(r['bound'])} written to {a.out} (valid {a.days} days)\n")
    else:
        print(r["token"])


if __name__ == "__main__":
    asyncio.run(main())
