"""GitHub Enterprise Server via REST, using the caller's own PAT."""

import base64

from .. import config, creds
from ..http import clip, request


def _h(sub: str) -> dict:
    tok = creds.get("github")["token"]
    return {
        "Authorization": f"Bearer {tok}",
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
    }


async def whoami(sub: str) -> dict:
    u = (await request("github", "GET", f"{config.GITHUB_API}/user", headers=_h(sub))).json()
    return {"login": u.get("login"), "name": u.get("name"), "email": u.get("email")}


async def get_file(sub: str, owner: str, repo: str, path: str, ref: str | None = None) -> dict:
    params = {"ref": ref} if ref else None
    r = await request(
        "github", "GET", f"{config.GITHUB_API}/repos/{owner}/{repo}/contents/{path.lstrip('/')}",
        headers=_h(sub), params=params,
    )
    data = r.json()
    if isinstance(data, list):  # a directory
        return {"type": "dir", "entries": [{"name": e["name"], "type": e["type"], "path": e["path"]} for e in data]}
    text = base64.b64decode(data.get("content", "")).decode("utf-8", errors="replace")
    return {"type": "file", "path": data["path"], "sha": data["sha"], "size": data["size"], "text": clip(text)}


async def list_pull_requests(sub: str, owner: str, repo: str, state: str = "open", limit: int = 20) -> list[dict]:
    r = await request(
        "github", "GET", f"{config.GITHUB_API}/repos/{owner}/{repo}/pulls",
        headers=_h(sub), params={"state": state, "per_page": min(limit, 100)},
    )
    return [
        {"number": p["number"], "title": p["title"], "author": p["user"]["login"],
         "head": p["head"]["ref"], "base": p["base"]["ref"], "url": p["html_url"]}
        for p in r.json()
    ]


async def get_pull_request_files(sub: str, owner: str, repo: str, number: int) -> list[dict]:
    r = await request(
        "github", "GET", f"{config.GITHUB_API}/repos/{owner}/{repo}/pulls/{number}/files",
        headers=_h(sub), params={"per_page": 100},
    )
    return [
        {"filename": f["filename"], "status": f["status"], "additions": f["additions"],
         "deletions": f["deletions"], "patch": clip(f.get("patch", ""))[:4000]}
        for f in r.json()
    ]
