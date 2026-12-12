"""Figma REST with the caller's own personal access token."""

import re

from .. import config, creds
from ..http import request


def _h(sub: str) -> dict:
    return {"X-Figma-Token": creds.get("figma")["token"]}


def file_key(url_or_key: str) -> str:
    m = re.search(r"figma\.com/(?:file|design|proto|board)/([A-Za-z0-9]+)", url_or_key)
    return m.group(1) if m else url_or_key


def node_id(url_or_id: str) -> str | None:
    m = re.search(r"node-id=([0-9]+[-:][0-9]+)", url_or_id)
    return m.group(1).replace("-", ":") if m else (url_or_id if ":" in url_or_id else None)


async def whoami(sub: str) -> dict:
    u = (await request("figma", "GET", f"{config.FIGMA_API}/me", headers=_h(sub))).json()
    return {"id": u.get("id"), "handle": u.get("handle"), "email": u.get("email")}


def _summ(n: dict, depth: int, max_depth: int) -> dict:
    out = {"id": n.get("id"), "name": n.get("name"), "type": n.get("type")}
    if n.get("characters"):
        out["text"] = n["characters"][:200]
    kids = n.get("children") or []
    if kids and depth < max_depth:
        out["children"] = [_summ(c, depth + 1, max_depth) for c in kids[:60]]
    elif kids:
        out["childCount"] = len(kids)
    return out


async def get_file(sub: str, url_or_key: str, depth: int = 2) -> dict:
    key = file_key(url_or_key)
    nid = node_id(url_or_key)
    if nid:
        r = await request("figma", "GET", f"{config.FIGMA_API}/files/{key}/nodes",
                          headers=_h(sub), params={"ids": nid, "depth": depth + 1})
        data = r.json()
        doc = data["nodes"][nid]["document"]
        return {"file": data.get("name"), "node": _summ(doc, 0, depth)}
    r = await request("figma", "GET", f"{config.FIGMA_API}/files/{key}",
                      headers=_h(sub), params={"depth": depth + 1})
    data = r.json()
    return {"file": data.get("name"), "lastModified": data.get("lastModified"),
            "document": _summ(data["document"], 0, depth)}


async def get_images(sub: str, url_or_key: str, node_ids: list[str], fmt: str = "png", scale: float = 2) -> dict:
    key = file_key(url_or_key)
    ids = ",".join(i.replace("-", ":") for i in node_ids)
    r = await request("figma", "GET", f"{config.FIGMA_API}/images/{key}",
                      headers=_h(sub), params={"ids": ids, "format": fmt, "scale": scale})
    return {"images": r.json().get("images", {})}  # temporary signed URLs to rendered images
