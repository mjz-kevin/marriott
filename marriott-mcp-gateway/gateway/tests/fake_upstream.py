"""Tiny stdio MCP server used by the pool tests (stands in for harness-mcp-v2).

Tools:
  whoami          -> the FAKE_TOKEN this process was started with (proves per-user isolation)
  sleep(seconds)  -> sleeps, then returns its pid (concurrency / long calls during reaping)
  crash           -> exits the process (crash recovery)
"""

import asyncio
import os

from mcp.server.mcpserver import MCPServer

mcp = MCPServer(name="fake-upstream")
STARTUP_DELAY = float(os.environ.get("FAKE_STARTUP_DELAY", "0"))


@mcp.tool()
async def whoami() -> dict:
    return {"token": os.environ.get("FAKE_TOKEN", ""), "pid": os.getpid()}


@mcp.tool()
async def sleep(seconds: float) -> dict:
    await asyncio.sleep(seconds)
    return {"slept": seconds, "pid": os.getpid()}


@mcp.tool()
async def crash() -> str:
    os._exit(3)


if __name__ == "__main__":
    if STARTUP_DELAY:
        import time
        time.sleep(STARTUP_DELAY)  # simulate a heavy node MCP booting
    mcp.run("stdio")
