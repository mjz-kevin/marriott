"""Harness REST (read-only in this prototype) with the caller's own API key."""

from .. import config, creds
from ..http import request


def _ctx(sub: str) -> tuple[dict, str]:
    c = creds.get("harness")
    return {"x-api-key": c["api_key"], "Accept": "application/json"}, c["account_id"]


async def whoami(sub: str) -> dict:
    h, acct = _ctx(sub)
    r = await request("harness", "GET", f"{config.HARNESS_API}/ng/api/user/currentUser",
                      headers=h, params={"accountIdentifier": acct})
    d = (r.json() or {}).get("data") or {}
    return {"name": d.get("name"), "email": d.get("email"), "uuid": d.get("uuid")}


async def list_pipelines(sub: str, org: str, project: str, search: str = "", limit: int = 20) -> list[dict]:
    h, acct = _ctx(sub)
    r = await request(
        "harness", "POST", f"{config.HARNESS_API}/pipeline/api/pipelines/list",
        headers={**h, "Content-Type": "application/json"},
        params={"accountIdentifier": acct, "orgIdentifier": org, "projectIdentifier": project,
                "searchTerm": search, "size": min(limit, 100), "page": 0},
        json={"filterType": "PipelineSetup"},
    )
    content = ((r.json() or {}).get("data") or {}).get("content", [])
    return [{"identifier": p.get("identifier"), "name": p.get("name")} for p in content]
