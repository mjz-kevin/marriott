"""Real-package check: N users each get their own harness-mcp-v2 child via the pool.

Uses dummy PATs (no Harness call is made - tools/list is served locally by the package),
so it measures only what the pool controls: cold start time, per-child memory, isolation.

  .venv/bin/python -m gateway.tests.real_harness --users 10
"""

import argparse
import asyncio
import json
import subprocess
import sys
import time
from pathlib import Path

from gateway import stdio_pool as pool

UPS = json.loads((Path(__file__).resolve().parents[2] / "upstreams.example.json").read_text())


def rss_mb(pids: list[int]) -> float:
    out = subprocess.run(["ps", "-o", "rss=", "-p", ",".join(map(str, pids))], capture_output=True, text=True).stdout
    return sum(int(x) for x in out.split()) / 1024


def node_children() -> list[int]:
    out = subprocess.run(["pgrep", "-f", "harness-mcp-v2/build/index.js"], capture_output=True, text=True).stdout
    return [int(x) for x in out.split()]


async def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--users", type=int, default=10)
    a = ap.parse_args()
    up = UPS["harness"]

    async def one(i: int):
        t0 = time.monotonic()
        async with pool.use(f"user{i}", "harness", up, {"api_key": f"pat.dummy{i}.x.y", "account_id": f"acct{i}"}) as s:
            tools = (await s.list_tools()).tools
        return time.monotonic() - t0, len(tools)

    t0 = time.monotonic()
    res = await asyncio.gather(*(one(i) for i in range(a.users)))
    total = time.monotonic() - t0
    pids = node_children()
    mem = rss_mb(pids)
    warm0 = time.monotonic()
    await asyncio.gather(*(one(i) for i in range(a.users)))
    warm = time.monotonic() - warm0
    print(f"users={a.users} children={len(pids)} tools/child={res[0][1]}")
    print(f"cold start: all {total:.1f}s, slowest user {max(r[0] for r in res):.1f}s")
    print(f"warm tools/list for all users: {warm:.2f}s")
    print(f"memory: total {mem:.0f} MB, per child {mem / max(len(pids), 1):.0f} MB")
    await pool.shutdown()
    await asyncio.sleep(0.5)
    left = node_children()
    print(f"after shutdown: {len(left)} children left")
    return 0 if len(pids) == a.users and not left else 1


if __name__ == "__main__":
    sys.exit(asyncio.run(main()))
