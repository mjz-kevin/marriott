"""Per-user pool of official stdio MCP servers (Harness / Figma / GitHub ...).

One child process per (sub, upstream). The caller's PAT goes into THAT child's environment only,
so two users never share a process or a credential. The child is kept alive and reused across
calls (one ClientSession multiplexes concurrent JSON-RPC requests), and reaped when idle.

Concurrency rules (exercised by gateway/tests/stress_pool.py):
  * start once      - a per-key lock makes concurrent first calls share one spawn;
  * bounded spawns  - a global semaphore caps simultaneous cold starts (morning-login herd);
  * bounded size    - MAX_PROCS caps live children; beyond it new users get a clear "busy" error;
  * no killing work - a child with in-flight calls is never reaped;
  * PAT rotation    - a changed credential drains the old child (its calls finish) and new calls
                      get a new child;
  * crash recovery  - a dead child is dropped and restarted on the next call.

The SDK's stdio_client is an async context manager bound to the task that entered it, so each
child lives in its own background task that holds the context open until told to stop.
"""

import asyncio
import hashlib
import json
import logging
import os
import shutil
import time
from contextlib import AsyncExitStack, asynccontextmanager
from dataclasses import dataclass, field

from mcp import ClientSession, StdioServerParameters
from mcp.client.stdio import stdio_client
from mcp.shared.exceptions import MCPError
from mcp_types import CONNECTION_CLOSED

from . import config

log = logging.getLogger("mcpgw.pool")

IDLE_SECS = float(os.environ.get("MCPGW_POOL_IDLE_SECS", "600"))
MAX_PROCS = int(os.environ.get("MCPGW_POOL_MAX_PROCS", "200"))
SPAWN_CONCURRENCY = int(os.environ.get("MCPGW_POOL_SPAWN_CONCURRENCY", "12"))
INIT_TIMEOUT = float(os.environ.get("MCPGW_POOL_INIT_TIMEOUT", "60"))
REAP_EVERY = float(os.environ.get("MCPGW_POOL_REAP_EVERY", "30"))
PING_AFTER_IDLE = float(os.environ.get("MCPGW_POOL_PING_AFTER_IDLE", "30"))  # health-check stale children


class PoolBusy(RuntimeError):
    pass


@dataclass(eq=False)
class _Proc:
    key: tuple[str, str]
    cred_ver: str
    session: ClientSession | None = None
    ready: asyncio.Event = field(default_factory=asyncio.Event)
    stop: asyncio.Event = field(default_factory=asyncio.Event)
    task: asyncio.Task | None = None
    error: BaseException | None = None
    inflight: int = 0
    draining: bool = False
    started: float = field(default_factory=time.monotonic)
    last_used: float = field(default_factory=time.monotonic)

    @property
    def alive(self) -> bool:
        return (self.session is not None and not self.stop.is_set()
                and self.task is not None and not self.task.done())


_procs: dict[tuple[str, str], _Proc] = {}
_draining: set[_Proc] = set()  # rotated-out children still finishing their calls
_locks: dict[tuple[str, str], asyncio.Lock] = {}
_spawn_sem: asyncio.Semaphore | None = None
_reaper: asyncio.Task | None = None


def cred_version(cred: dict) -> str:
    """Fingerprint of a credential; a new PAT in a re-issued token changes it."""
    return hashlib.sha256(json.dumps(cred, sort_keys=True).encode()).hexdigest()[:16]


def _expand(s: str) -> str:
    return os.path.expanduser(os.path.expandvars(s))


def _params(up: dict, cred: dict) -> StdioServerParameters:
    cmd = _expand(up["command"])
    cmd = shutil.which(cmd) or cmd
    # The SDK adds only a minimal default env (HOME, PATH, USER ...): the gateway's own secrets,
    # key paths and other users' data never reach the child.
    env = {k: os.environ[k] for k in up.get("pass_env", []) if k in os.environ}
    env.update({k: _expand(str(v)) for k, v in up.get("env", {}).items()})
    for var, fld in up.get("cred_env", {}).items():
        if fld not in cred:
            raise KeyError(f"credential has no field {fld!r} (needed for {var})")
        env[var] = str(cred[fld])
    return StdioServerParameters(command=cmd, args=[_expand(a) for a in up.get("args", [])], env=env)


def _errlog(name: str):
    """Child stderr goes to a private per-upstream file, never to the gateway console."""
    d = config.HOME / "upstream-logs"
    d.mkdir(parents=True, exist_ok=True, mode=0o700)
    fd = os.open(d / f"{name}.log", os.O_WRONLY | os.O_CREAT | os.O_APPEND, 0o600)
    return os.fdopen(fd, "a", buffering=1)


async def _run(p: _Proc, name: str, params: StdioServerParameters) -> None:
    sub = p.key[0]
    try:
        with _errlog(name) as err:
            async with AsyncExitStack() as stack:
                read, write = await stack.enter_async_context(stdio_client(params, errlog=err))
                session = await stack.enter_async_context(ClientSession(read, write))
                await asyncio.wait_for(session.initialize(), timeout=INIT_TIMEOUT)
                p.session = session
                p.ready.set()
                log.info(json.dumps({"event": "upstream_started", "upstream": name, "sub": sub,
                                     "ms": int((time.monotonic() - p.started) * 1000)}))
                await p.stop.wait()  # hold the child open until reaped / rotated / shutdown
    except BaseException as e:  # incl. CancelledError on shutdown
        p.error = e
        if not isinstance(e, asyncio.CancelledError):
            log.warning(json.dumps({"event": "upstream_exit", "upstream": name, "sub": sub,
                                    "error": f"{type(e).__name__}: {str(e)[:200]}"}))
    finally:
        p.session = None
        p.ready.set()  # wake waiters even on failure
        if _procs.get(p.key) is p:
            _procs.pop(p.key, None)
        _draining.discard(p)
        log.info(json.dumps({"event": "upstream_stopped", "upstream": name, "sub": sub}))


def _retire(p: _Proc) -> None:
    """Stop routing new calls to p; stop the child once its in-flight calls finish."""
    if _procs.get(p.key) is p:
        _procs.pop(p.key, None)
    p.draining = True
    if p.inflight == 0:
        p.stop.set()
    else:
        _draining.add(p)


def _ensure_background() -> None:
    global _spawn_sem, _reaper
    if _spawn_sem is None:
        _spawn_sem = asyncio.Semaphore(SPAWN_CONCURRENCY)
    if _reaper is None or _reaper.done():
        _reaper = asyncio.create_task(_reap_loop(), name="mcpgw-pool-reaper")


async def _acquire(sub: str, name: str, up: dict, cred: dict) -> _Proc:
    _ensure_background()
    key, ver = (sub, name), cred_version(cred)
    async with _locks.setdefault(key, asyncio.Lock()):
        p = _procs.get(key)
        if p is not None and p.ready.is_set() and not p.alive:
            _procs.pop(key, None)  # crashed: drop, restart below
            p = None
        if (p is not None and p.inflight == 0 and p.cred_ver == ver
                and time.monotonic() - p.last_used > PING_AFTER_IDLE):
            try:  # idle for a while: make sure it didn't die quietly before handing it out
                await asyncio.wait_for(p.session.send_ping(), timeout=5)
            except Exception:
                log.warning(json.dumps({"event": "upstream_ping_failed", "upstream": name, "sub": sub}))
                _retire(p)
                p.stop.set()
                p = None
        if p is not None and p.cred_ver != ver:
            log.info(json.dumps({"event": "upstream_rotate", "upstream": name, "sub": sub}))
            _retire(p)  # PAT changed: old child finishes its calls, new calls get a new child
            p = None
        if p is None:
            if len(_procs) + len(_draining) >= MAX_PROCS:
                raise PoolBusy(f"gateway busy: {MAX_PROCS} upstream processes running, retry shortly")
            params = _params(up, cred)
            p = _Proc(key=key, cred_ver=ver)
            _procs[key] = p
            async with _spawn_sem:  # bounds concurrent cold starts
                p.started = time.monotonic()
                p.task = asyncio.create_task(_run(p, name, params), name=f"mcpgw-{name}")
                await p.ready.wait()
        if not p.alive:
            err = p.error
            if _procs.get(key) is p:
                _procs.pop(key, None)
            raise RuntimeError(f"{name} MCP failed to start: {type(err).__name__}: {str(err)[:300]}")
        p.inflight += 1  # taken under the lock: the reaper can never stop a just-acquired child
        p.last_used = time.monotonic()
        return p


@asynccontextmanager
async def use(sub: str, name: str, up: dict, cred: dict):
    """`async with use(...) as session:` -> that user's live ClientSession for this upstream."""
    p = await _acquire(sub, name, up, cred)
    try:
        yield p.session
    except (MCPError, OSError, EOFError) as e:
        # The child died under us (crash / OOM / killed). Not retried: the call may already have
        # had side effects upstream. Drop the child so the next call starts a fresh one.
        if not isinstance(e, MCPError) or e.code == CONNECTION_CLOSED:
            log.warning(json.dumps({"event": "upstream_lost", "upstream": name, "sub": sub}))
            _retire(p)
            p.stop.set()
        raise
    finally:
        p.inflight -= 1
        p.last_used = time.monotonic()
        if p.draining and p.inflight == 0:
            p.stop.set()


async def _reap_loop() -> None:
    while True:
        await asyncio.sleep(REAP_EVERY)
        reap_idle()


def reap_idle(now: float | None = None) -> int:
    now = time.monotonic() if now is None else now
    n = 0
    for key, p in list(_procs.items()):
        lock = _locks.get(key)
        if lock is not None and lock.locked():
            continue  # being acquired right now
        if p.inflight == 0 and now - p.last_used > IDLE_SECS:
            _retire(p)
            n += 1
    for key in [k for k, lk in _locks.items() if k not in _procs and not lk.locked()]:
        _locks.pop(key, None)  # the lock table must not grow with every user ever seen
    return n


def stop_user(sub: str) -> int:
    """Revocation hook: stop every child of one user (in-flight calls finish first)."""
    victims = [p for k, p in list(_procs.items()) if k[0] == sub]
    for p in victims:
        _retire(p)
    return len(victims)


def stats(sub: str | None = None) -> list[dict]:
    now = time.monotonic()
    return [{"upstream": p.key[1], "alive": p.alive, "inflight": p.inflight, "draining": p.draining,
             "idle_s": int(now - p.last_used), "age_s": int(now - p.started)}
            for p in [*_procs.values(), *_draining] if sub is None or p.key[0] == sub]


def count() -> int:
    return len(_procs) + len(_draining)


async def shutdown() -> None:
    global _reaper, _spawn_sem
    if _reaper:
        _reaper.cancel()
        _reaper = None
    procs = [*_procs.values(), *_draining]
    for p in procs:
        p.stop.set()
    await asyncio.gather(*(p.task for p in procs if p.task), return_exceptions=True)
    _procs.clear()
    _draining.clear()
    _locks.clear()
    _spawn_sem = None
