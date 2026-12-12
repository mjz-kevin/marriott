"""Concurrency / lifecycle tests for gateway.stdio_pool, against a fake stdio MCP.

  .venv/bin/python -m gateway.tests.stress_pool            # all scenarios
  .venv/bin/python -m gateway.tests.stress_pool --users 50 # bigger herd

Each scenario prints PASS/FAIL and the measured numbers; exit code 1 if any fails.
"""

import argparse
import asyncio
import json
import os
import resource
import sys
import tempfile
import time
from pathlib import Path

os.environ.setdefault("MCPGW_HOME", tempfile.mkdtemp(prefix="mcpgw-test-"))

from gateway import stdio_pool as pool  # noqa: E402

FAKE = str(Path(__file__).with_name("fake_upstream.py"))
UP = {"transport": "stdio", "backend": "fake", "command": sys.executable, "args": [FAKE],
      "env": {"PYTHONPATH": str(Path(__file__).resolve().parents[2])},
      "cred_env": {"FAKE_TOKEN": "token"}}
results: list[tuple[str, bool, str]] = []


def cred(sub: str, v: int = 1) -> dict:
    return {"token": f"pat-{sub}-v{v}"}


def data(res) -> dict:
    if res.structured_content:
        sc = res.structured_content
        return sc.get("result", sc) if isinstance(sc, dict) else sc
    return json.loads(res.content[0].text)


async def call(sub: str, tool: str, args: dict | None = None, v: int = 1, up: dict = UP):
    async with pool.use(sub, "fake", up, cred(sub, v)) as s:
        return data(await s.call_tool(tool, args or {}))


def check(name: str, ok: bool, detail: str) -> None:
    results.append((name, ok, detail))
    print(f"  {'PASS' if ok else 'FAIL'}  {name}: {detail}", flush=True)


async def reset() -> None:
    await pool.shutdown()


# ---------------------------------------------------------------- scenarios
async def s_isolation(users: int) -> None:
    """N users at once: each gets its own child and sees only its own PAT."""
    t0 = time.monotonic()
    outs = await asyncio.gather(*(call(f"u{i}", "whoami") for i in range(users)))
    ms = int((time.monotonic() - t0) * 1000)
    wrong = [i for i, o in enumerate(outs) if o["token"] != f"pat-u{i}-v1"]
    pids = {o["pid"] for o in outs}
    check("isolation", not wrong and len(pids) == users and pool.count() == users,
          f"{users} users -> {len(pids)} processes, wrong-token={len(wrong)}, cold start all {ms} ms")


async def s_single_spawn() -> None:
    """One user fires 30 calls before its child exists: exactly one child is started."""
    outs = await asyncio.gather(*(call("solo", "whoami") for _ in range(30)))
    check("single spawn", len({o["pid"] for o in outs}) == 1 and pool.count() == 1,
          f"30 concurrent first calls -> {len({o['pid'] for o in outs})} process")


async def s_multiplex() -> None:
    """Calls of one user run concurrently on one session (10 x 1 s ≈ 1 s, not 10 s)."""
    await call("mx", "whoami")
    t0 = time.monotonic()
    outs = await asyncio.gather(*(call("mx", "sleep", {"seconds": 1}) for _ in range(10)))
    el = time.monotonic() - t0
    check("multiplex", el < 3 and len({o["pid"] for o in outs}) == 1,
          f"10 parallel 1s calls on one child took {el:.2f}s")


async def s_spawn_bound(users: int) -> None:
    """Herd with slow boots: never more than SPAWN_CONCURRENCY children starting at once."""
    slow = {**UP, "env": {**UP["env"], "FAKE_STARTUP_DELAY": "0.5"}}
    peak, starting = 0, 0
    orig = pool._run

    async def counting(p, name, params):
        nonlocal peak, starting
        starting += 1
        peak = max(peak, starting)
        task = asyncio.ensure_future(orig(p, name, params))
        await p.ready.wait()
        starting -= 1
        await task

    pool._run = counting
    try:
        t0 = time.monotonic()
        await asyncio.gather(*(call(f"h{i}", "whoami", up=slow) for i in range(users)))
        el = time.monotonic() - t0
    finally:
        pool._run = orig
    check("spawn bound", peak <= pool.SPAWN_CONCURRENCY,
          f"{users} slow cold starts, peak concurrent starts {peak} (limit {pool.SPAWN_CONCURRENCY}), total {el:.1f}s")


async def s_reap_spares_inflight() -> None:
    """Reaper runs while a long call is in flight: the call survives, the idle child goes."""
    await call("idle", "whoami")
    long = asyncio.create_task(call("busy", "sleep", {"seconds": 2}))
    await asyncio.sleep(0.5)
    n = pool.reap_idle(now=time.monotonic() + pool.IDLE_SECS + 1)  # pretend everything is idle
    out = await long
    left = {r["upstream"] for r in pool.stats("busy")}
    await asyncio.sleep(0.3)
    check("reap spares in-flight", out["slept"] == 2 and n == 1 and pool.stats("idle") == [] and left == {"fake"},
          f"reaped {n} idle child, long call finished ok, busy child kept")


async def s_rotation() -> None:
    """PAT changes mid-call: old call finishes on old child; new calls see the new PAT."""
    await call("rot", "whoami", v=1)
    old = asyncio.create_task(call("rot", "sleep", {"seconds": 1.5}, v=1))
    await asyncio.sleep(0.3)
    new = await call("rot", "whoami", v=2)
    o = await old
    await asyncio.sleep(0.3)
    check("pat rotation", new["token"] == "pat-rot-v2" and o["slept"] == 1.5 and new["pid"] != o["pid"]
          and pool.count() == 1,
          f"old call kept pid {o['pid']} and finished; new PAT on pid {new['pid']}; old child drained")


async def s_crash() -> None:
    """Child dies: next call transparently gets a fresh child."""
    a = await call("cr", "whoami")
    try:
        await asyncio.wait_for(call("cr", "crash"), timeout=5)
    except Exception:
        pass
    await asyncio.sleep(0.5)
    b = await call("cr", "whoami")
    check("crash recovery", a["pid"] != b["pid"] and b["token"] == "pat-cr-v1",
          f"pid {a['pid']} died -> restarted as {b['pid']}")


async def s_idle_crash() -> None:
    """Child is killed while idle (OOM / kill): the next call must not fail."""
    a = await call("ic", "whoami")
    os.kill(a["pid"], 9)
    await asyncio.sleep(0.5)
    old = pool.PING_AFTER_IDLE
    pool.PING_AFTER_IDLE = 0  # treat it as stale so the health check runs
    try:
        b = await call("ic", "whoami")
    finally:
        pool.PING_AFTER_IDLE = old
    check("idle crash", b["pid"] != a["pid"], f"pid {a['pid']} killed while idle -> next call ok on {b['pid']}")


async def s_max_procs() -> None:
    old = pool.MAX_PROCS
    pool.MAX_PROCS = 3
    try:
        await asyncio.gather(*(call(f"m{i}", "whoami") for i in range(3)))
        try:
            await call("m-overflow", "whoami")
            ok, detail = False, "4th user was admitted"
        except pool.PoolBusy as e:
            ok, detail = True, f"4th user refused: {e}"
    finally:
        pool.MAX_PROCS = old
    check("max procs", ok, detail)


async def s_revoke() -> None:
    await call("rv", "whoami")
    n = pool.stop_user("rv")
    await asyncio.sleep(0.3)
    check("revoke", n == 1 and pool.stats("rv") == [], f"stop_user stopped {n} child")


async def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--users", type=int, default=30)
    a = ap.parse_args()
    soft, hard = resource.getrlimit(resource.RLIMIT_NOFILE)
    print(f"fd limit {soft}/{hard}; pool: spawn<={pool.SPAWN_CONCURRENCY}, max={pool.MAX_PROCS}", flush=True)
    for name, fn in [("isolation", lambda: s_isolation(a.users)), ("single spawn", s_single_spawn),
                     ("multiplex", s_multiplex), ("spawn bound", lambda: s_spawn_bound(a.users)),
                     ("reap", s_reap_spares_inflight), ("rotation", s_rotation), ("crash", s_crash), ("idle crash", s_idle_crash),
                     ("max procs", s_max_procs), ("revoke", s_revoke)]:
        try:
            await fn()
        except Exception as e:
            check(name, False, f"{type(e).__name__}: {e}")
        await reset()
    failed = [r for r in results if not r[1]]
    print(f"\n{len(results) - len(failed)}/{len(results)} passed", flush=True)
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(asyncio.run(main()))
