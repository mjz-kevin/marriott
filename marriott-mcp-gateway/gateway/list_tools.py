"""List tools through the gateway as the token owner (shows merged local + upstream tools).

  .venv/bin/python -m gateway.list_tools --token-file token-harness.txt [--grep harness__]
"""

import argparse
import asyncio
from pathlib import Path

import httpx2
from mcp import ClientSession
from mcp.client.streamable_http import streamable_http_client

from . import config


async def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--token-file", type=Path, required=True)
    ap.add_argument("--grep", default="")
    a = ap.parse_args()
    http = httpx2.AsyncClient(headers={"Authorization": f"Bearer {a.token_file.read_text().strip()}"}, timeout=120)
    async with streamable_http_client(config.AUDIENCE, http_client=http) as (read, write, *_):
        async with ClientSession(read, write) as s:
            await s.initialize()
            tools = (await s.list_tools()).tools
    shown = [t for t in tools if a.grep in t.name]
    for t in shown:
        print(f"{t.name:45} {(t.description or '').splitlines()[0][:80]}")
    print(f"\n{len(shown)} / {len(tools)} tools")


if __name__ == "__main__":
    asyncio.run(main())
