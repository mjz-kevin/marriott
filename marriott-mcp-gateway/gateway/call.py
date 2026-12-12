"""Call one tool through the gateway as the token owner.

  uv run python -m gateway.call --token-file token.txt jira_get_issue '{"key":"GCD-489"}'
"""

import asyncio
import json
import sys
from pathlib import Path

import httpx2
from mcp import ClientSession
from mcp.client.streamable_http import streamable_http_client

from . import config


async def main() -> None:
    if len(sys.argv) < 4 or sys.argv[1] != "--token-file":
        raise SystemExit(__doc__)
    token = Path(sys.argv[2]).read_text().strip()
    name, args = sys.argv[3], json.loads(sys.argv[4]) if len(sys.argv) > 4 else {}
    http = httpx2.AsyncClient(headers={"Authorization": f"Bearer {token}"}, timeout=90)
    async with streamable_http_client(config.AUDIENCE, http_client=http) as (read, write, *_):
        async with ClientSession(read, write) as s:
            await s.initialize()
            r = await s.call_tool(name, args)
            body = r.structured_content if r.structured_content is not None else [getattr(c, "text", c) for c in r.content]
            print(("ERROR " if r.is_error else "") + json.dumps(body, ensure_ascii=False, indent=2)[:3000])


if __name__ == "__main__":
    asyncio.run(main())
