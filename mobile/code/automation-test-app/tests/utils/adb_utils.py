import os
import re
import shutil
import signal
import subprocess
import sys
import time
from pathlib import Path
from tests.settings import SETTINGS
from tests.utils.logger import logger

ADB_COMMAND_TIMEOUT = 60  # hung adb is treated as failure after this many seconds
_KILL_WAIT_SECONDS = 3
_ADB_BIN_DEFAULT = "adb"


def _timeout_failure(timeout: int, text: bool) -> dict:
    msg = f"Command timed out after {timeout} seconds"
    return {
        "success": False,
        "stdout": "" if text else b"",
        "stderr": msg if text else msg.encode(),
        "returncode": -1,
    }


def _popen_isolation_kwargs() -> dict:
    """Start adb in its own process group so a hung child can be killed as a tree."""
    if sys.platform == "win32":
        return {"creationflags": subprocess.CREATE_NEW_PROCESS_GROUP}
    return {"start_new_session": True}


def _kill_process_tree(proc: subprocess.Popen) -> None:
    if proc.poll() is not None:
        return
    if sys.platform == "win32":
        try:
            subprocess.run(
                ["taskkill", "/F", "/T", "/PID", str(proc.pid)],
                capture_output=True,
                timeout=_KILL_WAIT_SECONDS,
            )
        except Exception:
            pass
        try:
            proc.kill()
        except OSError:
            pass
        return
    try:
        os.killpg(proc.pid, signal.SIGKILL)
    except (ProcessLookupError, PermissionError, OSError):
        try:
            proc.kill()
        except OSError:
            pass


def _close_streams(proc: subprocess.Popen) -> None:
    for stream in (proc.stdin, proc.stdout, proc.stderr):
        if stream is None:
            continue
        try:
            stream.close()
        except OSError:
            pass


def _effective_timeout(timeout: int | None) -> int:
    if not timeout or timeout <= 0:
        return ADB_COMMAND_TIMEOUT
    return min(int(timeout), ADB_COMMAND_TIMEOUT)


def _run_timed_command(full_cmd: list, timeout: int, text: bool) -> dict:
    """Run a command with a hard timeout; never block the caller indefinitely."""
    timeout = _effective_timeout(timeout)
    cmd_text = " ".join(str(part) for part in full_cmd)
    empty_out = "" if text else b""
    proc = None
    try:
        # Do not use `with Popen(...)`: its __exit__ calls wait() with no timeout
        # and can freeze the whole suite if the child is stuck in uninterruptible I/O.
        proc = subprocess.Popen(
            full_cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=text,
            **_popen_isolation_kwargs(),
        )
        try:
            stdout, stderr = proc.communicate(timeout=timeout)
        except subprocess.TimeoutExpired:
            logger.error(f"Command timed out after {timeout}s: {cmd_text}")
            _kill_process_tree(proc)
            try:
                proc.communicate(timeout=_KILL_WAIT_SECONDS)
            except subprocess.TimeoutExpired:
                logger.error(f"Process still hung after kill, abandoning: {cmd_text}")
                _close_streams(proc)
            return _timeout_failure(timeout, text)

        if text:
            stdout = (stdout or "").strip()
            stderr = (stderr or "").strip()
        else:
            stdout = stdout or b""
            stderr = stderr or b""

        return {
            "success": proc.returncode == 0,
            "stdout": stdout,
            "stderr": stderr,
            "returncode": proc.returncode if proc.returncode is not None else -2,
        }
    except Exception as e:
        if proc is not None and proc.poll() is None:
            _kill_process_tree(proc)
            _close_streams(proc)
        err = str(e)
        return {
            "success": False,
            "stdout": empty_out,
            "stderr": err if text else err.encode(),
            "returncode": -2,
        }


def run_adb_command(
    cmd: list, timeout: int = ADB_COMMAND_TIMEOUT, *, text: bool = True
) -> dict:
    """
    执行 ADB 命令。超过 timeout（最长 60s）未返回则杀进程并按失败处理，避免卡死测试进程。

    Args:
        cmd (list): ADB 命令参数列表，例如 ["shell", "am", "force-stop", "com.example.app"]
        timeout (int): 超时时间（秒），上限为 60
        text (bool): True 时 stdout/stderr 为 str；False 时为 bytes（如截图）

    Returns:
        dict: {
            "success": bool,
            "stdout": str | bytes,
            "stderr": str | bytes,
            "returncode": int
        }
    """
    adb_bin = os.getenv("ADB_PATH", _ADB_BIN_DEFAULT)
    full_cmd = [adb_bin] + list(cmd)
    logger.debug(f"Running ADB command: {' '.join(str(part) for part in full_cmd)}")
    output = _run_timed_command(full_cmd, timeout=timeout, text=text)
    if output["returncode"] == -2:
        err = output["stderr"]
        if isinstance(err, bytes):
            err = err.decode("utf-8", errors="replace")
        logger.error(f"Unexpected error running ADB command: {err}")
        return output
    if not output["success"] and output["returncode"] != -1:
        err = output["stderr"]
        if isinstance(err, bytes):
            err = err.decode("utf-8", errors="replace")
        logger.warning(f"ADB command failed: {err}")
    return output


def set_device_proxy(host: str, port: int, serial: str | None = None) -> bool:
    """Set system HTTP proxy on Android device/emulator."""
    serial_flag = ["-s", str(serial)] if serial else []
    proxy_value = f"{host}:{port}"
    res = run_adb_command(
        serial_flag + ["shell", "settings", "put", "global", "http_proxy", proxy_value],
        timeout=10,
    )
    if res["success"]:
        logger.info(f"Device proxy set to {proxy_value}")
    else:
        logger.error(f"Failed to set device proxy: {res['stderr'] or res['stdout']}")
    return res["success"]


def clear_device_proxy(serial: str | None = None) -> bool:
    """Clear system HTTP proxy on Android device/emulator."""
    serial_flag = ["-s", str(serial)] if serial else []
    res = run_adb_command(
        serial_flag + ["shell", "settings", "put", "global", "http_proxy", ":0"],
        timeout=10,
    )
    if res["success"]:
        logger.info("Device proxy cleared")
    else:
        logger.warning(f"Failed to clear device proxy: {res['stderr'] or res['stdout']}")
    return res["success"]


def clear_app_data(package: str, serial: str | None = None) -> bool:
    """Clear app data via adb pm clear (uninstall user data, keep app installed)."""
    if not package:
        logger.error("clear_app_data: package is empty")
        return False
    serial_flag = ["-s", str(serial)] if serial else []
    res = run_adb_command(serial_flag + ["shell", "pm", "clear", package], timeout=30)
    if res["success"]:
        logger.info(f"pm clear succeeded for {package}")
    else:
        logger.warning(f"pm clear failed for {package}: {res['stderr'] or res['stdout']}")
    return res["success"]


def clear_app_storage(package: str, serial: str | None = None) -> bool:
    if not package:
        logger.error("clear_app_storage: package is empty")
        return False
    package = str(package)

    serial_flag = ["-s", str(serial)] if serial else []

    def run_and_log(cmd_list):
        full = serial_flag + cmd_list
        res = run_adb_command(full, timeout=30)
        logger.debug(
            f"adb {' '.join(['adb'] + full)} -> returncode={res['returncode']} stdout={res['stdout']} stderr={res['stderr']}"
        )
        return res

    # 先检测 run-as 是否可用
    res = run_and_log(["shell", "run-as", package, "id"])
    if res["success"]:
        logger.info("run-as available, performing sh -c cleanup under app uid")
        # 在 app uid 下用 sh -c 执行复合命令：删除普通文件与隐藏文件，然后列目录
        cmd = (
            "sh -c "
            f'"rm -rf /data/data/{package}/files/* /data/data/{package}/files/.[!.]*; '
            f"rm -rf /data/data/{package}/cache/* /data/data/{package}/cache/.[!.]*; "
            f"rm -rf /data/data/{package}/code_cache/* /data/data/{package}/code_cache/.[!.]*; "
            f"rm -rf /data/data/{package}/shared_prefs/* /data/data/{package}/databases/*; "
            f'ls -la /data/data/{package}/files"'
        )
        # 这里把整个命令交给 run-as sh -c，避免本地 shell 展开
        res2 = run_and_log(["shell", "run-as", package] + cmd.split())
        # 注意：某些设备上 run-adb-command 会把每个列表项直接传给 adb，不通过本地 shell，所以这里构造形式能保证 device 端执行 sh -c
        if res2["success"]:
            logger.info("clear_app_storage: run-as sh -c executed")
            logger.debug(f"clear stdout: {res2['stdout']}")
            return True
        else:
            logger.warning(
                f"clear_app_storage: run-as sh -c failed: {res2['stderr'] or res2['stdout']}"
            )
    else:
        logger.info("run-as not available or failed, trying pm clear fallback")

    # pm clear fallback
    res = run_and_log(["shell", "pm", "clear", package])
    if res["success"] and ("Success" in res["stdout"] or res["stdout"] == ""):
        logger.info("pm clear succeeded")
        return True
    logger.warning(f"pm clear failed: {res['stderr'] or res['stdout']}")

    # root fallback（设备已 root）
    logger.info("trying su rm fallback (requires rooted device)")
    res = run_and_log(["shell", "su", "-c", f"rm -rf /data/data/{package}/*"])
    if res["success"]:
        logger.info("su rm succeeded")
        return True

    logger.error("All clear methods failed")
    return False


def set_night_mode(target_mode: str, serial: str | None = None) -> bool:
    """
    获取并设置 Android 设备的深色/浅色模式（Dark/Light Mode）

    Args:
        target_mode (str): 目标模式，必须是 "dark"、"light" 或 "auto"
        serial (str | None): ADB 设备序列号，None 表示使用默认设备

    Returns:
        bool: True 表示成功切换到目标模式，False 表示失败
    """
    if target_mode not in ("dark", "light", "auto"):
        logger.error(
            f"Invalid target_mode: {target_mode}. Must be 'dark', 'light', or 'auto'"
        )
        return False

    serial_flag = ["-s", str(serial)] if serial else []

    # Step 1: 获取当前模式
    res = run_adb_command(serial_flag + ["shell", "dumpsys", "uimode"], timeout=5)
    if not res["success"]:
        logger.error("Failed to get current UI mode via dumpsys uimode")
        return False

    # 解析当前 mNightMode 值
    current_mode_str = None
    for line in res["stdout"].splitlines():
        if "mNightMode=" in line:
            # 示例: mNightMode=2 (yes)
            parts = line.split()
            for part in parts:
                if "(yes)" in part:
                    current_mode_str = "dark"
                    break
                elif "(no)" in part:
                    current_mode_str = "light"
                    break
                elif "(auto)" in part:
                    current_mode_str = "auto"
                    break
            break

    if current_mode_str is None:
        logger.warning(
            "Could not parse current night mode from dumpsys output. Assuming 'light'."
        )
        current_mode_str = "light"

    logger.debug(f"Current night mode: {current_mode_str}, Target: {target_mode}")

    if current_mode_str == target_mode:
        logger.info(f"Night mode already set to '{target_mode}', no change needed.")
        return True

    # Step 2: 映射目标模式到 uimode 命令参数
    mode_map = {"dark": "yes", "light": "no", "auto": "auto"}
    uimode_arg = mode_map[target_mode]

    # Step 3: 执行切换命令
    res = run_adb_command(
        serial_flag + ["shell", "cmd", "uimode", "night", uimode_arg], timeout=5
    )
    if not res["success"]:
        logger.error(f"Failed to set night mode to '{target_mode}': {res['stderr']}")
        return False

    logger.info(f"Successfully set night mode to '{target_mode}'")
    return True


def is_android_emulator(serial: str | None = None) -> bool:
    serial = serial if serial is not None else os.getenv("DEVICE_ID", "")
    return bool(serial) and str(serial).startswith("emulator")


def restart_android_emulator(serial: str | None = None, boot_timeout: int = 180) -> None:
    """Ensure the emulator for DEVICE_ID is running on its console port.

    If none is running, start one and skip kill. If one is already running,
    kill it and start the same AVD again so the session begins from a clean VM.
    """
    serial = serial or os.getenv("DEVICE_ID", "")
    if not is_android_emulator(serial):
        return

    port = _emulator_console_port(serial)
    proc = _find_emulator_process(port)
    already_running = _emulator_already_running(serial, port, proc)
    avd_name = _resolve_avd_name(port, proc)

    if already_running:
        logger.info(f"Restarting emulator {serial} (AVD={avd_name}, port={port})")
        _kill_emulator(serial, port, proc)
    else:
        logger.info(
            f"Emulator {serial} not found; starting AVD={avd_name} on port={port} "
            "(skip kill)"
        )

    _start_emulator_process(avd_name, port)
    _wait_for_emulator_boot(serial, boot_timeout)
    logger.info(f"Emulator {serial} is ready")


def _emulator_console_port(serial: str) -> int:
    suffix = str(serial).rsplit("-", 1)[-1]
    try:
        return int(suffix)
    except ValueError as exc:
        raise ValueError(f"Cannot parse emulator console port from DEVICE_ID={serial}") from exc


def _device_adb_status(serial: str) -> str | None:
    res = run_adb_command(["devices"], timeout=10)
    if not res["success"]:
        return None
    for line in res["stdout"].splitlines()[1:]:
        parts = line.split()
        if len(parts) >= 2 and parts[0] == serial:
            return parts[1]
    return None


def _iter_qemu_cmds() -> list[tuple[int, str]]:
    try:
        result = subprocess.run(
            ["ps", "-ax", "-o", "pid=,command="],
            capture_output=True,
            text=True,
            timeout=10,
            check=False,
        )
    except (FileNotFoundError, subprocess.TimeoutExpired):
        return []
    processes = []
    for line in result.stdout.splitlines():
        line = line.strip()
        if "qemu-system" not in line:
            continue
        pid_str, _, cmd = line.partition(" ")
        try:
            processes.append((int(pid_str), cmd.strip()))
        except ValueError:
            continue
    return processes


def _avd_from_cmd(cmd: str) -> str | None:
    match = re.search(r"(?:^|\s)-avd\s+(\S+)", cmd)
    return match.group(1) if match else None


def _cmd_uses_port(cmd: str, port: int) -> bool:
    if re.search(rf"(?:^|\s)-port\s+{port}(?:\s|$)", cmd):
        return True
    if re.search(rf"(?:^|\s)-ports\s+{port},\d+", cmd):
        return True
    return False


def _pid_listening_on_port(port: int) -> int | None:
    try:
        result = subprocess.run(
            ["lsof", "-nP", f"-iTCP:{port}", "-sTCP:LISTEN"],
            capture_output=True,
            text=True,
            timeout=10,
            check=False,
        )
    except (FileNotFoundError, subprocess.TimeoutExpired):
        return None
    for line in result.stdout.splitlines()[1:]:
        parts = line.split()
        if len(parts) >= 2 and "qemu" in parts[0]:
            try:
                return int(parts[1])
            except ValueError:
                continue
    return None


def _emulator_already_running(
    serial: str, port: int, proc: tuple[int, str] | None
) -> bool:
    if proc is not None:
        return True
    if _device_adb_status(serial) is not None:
        return True
    return _pid_listening_on_port(port) is not None


def _kill_emulator(
    serial: str, port: int, proc: tuple[int, str] | None
) -> None:
    pid = proc[0] if proc is not None else _pid_listening_on_port(port)
    if pid is None:
        logger.warning(
            f"Emulator {serial} appears running but process was not found; "
            "continuing to start anyway"
        )
        return

    logger.info(f"Killing emulator process pid={pid}")
    _kill_pid(pid)
    deadline = time.time() + 30
    while time.time() < deadline:
        gone_from_adb = _device_adb_status(serial) is None
        gone_from_ps = _find_emulator_process(port) is None
        if gone_from_adb and gone_from_ps:
            break
        time.sleep(1)
    else:
        logger.warning(
            f"Emulator {serial} still listed after kill; continuing to start anyway"
        )
    time.sleep(2)


def _find_emulator_process(port: int) -> tuple[int, str] | None:
    for pid, cmd in _iter_qemu_cmds():
        if _cmd_uses_port(cmd, port):
            avd = _avd_from_cmd(cmd)
            if avd:
                return pid, avd
    listen_pid = _pid_listening_on_port(port)
    if listen_pid is None:
        return None
    for pid, cmd in _iter_qemu_cmds():
        if pid == listen_pid:
            avd = _avd_from_cmd(cmd)
            if avd:
                return pid, avd
    return None


def _kill_pid(pid: int, timeout: int = 15) -> None:
    try:
        os.kill(pid, signal.SIGTERM)
    except ProcessLookupError:
        return
    deadline = time.time() + timeout
    while time.time() < deadline:
        try:
            os.kill(pid, 0)
        except ProcessLookupError:
            return
        time.sleep(0.5)
    try:
        os.kill(pid, signal.SIGKILL)
    except ProcessLookupError:
        return


def _resolve_avd_name(port: int, proc: tuple[int, str] | None) -> str:
    if proc is not None:
        return proc[1]

    env_name = os.getenv("AVD_NAME", "").strip()
    if env_name:
        return env_name

    avds = _list_avds()
    if len(avds) == 1:
        return avds[0]

    logged = _avd_from_emulator_log(port)
    if logged:
        return logged

    raise RuntimeError(
        f"Cannot determine AVD name for emulator port {port}. "
        "Set AVD_NAME in env, or start the emulator with `-port` so the process can be identified."
    )


def _avd_from_emulator_log(port: int) -> str | None:
    log_path = SETTINGS.path.log / "emulator.log"
    if not log_path.is_file():
        return None
    pattern = re.compile(rf"-avd\s+(\S+)\s+-port\s+{port}(?:\s|$)")
    last = None
    try:
        for line in log_path.read_text(encoding="utf-8", errors="replace").splitlines():
            match = pattern.search(line)
            if match:
                last = match.group(1)
    except OSError:
        return None
    return last


def _emulator_bin() -> str:
    which = shutil.which("emulator")
    if which:
        return which
    for env_key in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        sdk = os.getenv(env_key)
        if not sdk:
            continue
        candidate = Path(sdk) / "emulator" / "emulator"
        if candidate.is_file():
            return str(candidate)
    raise FileNotFoundError(
        "emulator binary not found. Set ANDROID_HOME or add $ANDROID_HOME/emulator to PATH."
    )


def _list_avds() -> list[str]:
    try:
        result = subprocess.run(
            [_emulator_bin(), "-list-avds"],
            capture_output=True,
            text=True,
            timeout=15,
            check=False,
        )
    except (FileNotFoundError, subprocess.TimeoutExpired):
        return []
    if result.returncode != 0:
        return []
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def _start_emulator_process(avd_name: str, port: int) -> None:
    cmd = [_emulator_bin(), "-avd", avd_name, "-port", str(port)]
    log_path = SETTINGS.path.log / "emulator.log"
    log_path.parent.mkdir(parents=True, exist_ok=True)
    logger.info(f"Starting emulator: {' '.join(cmd)}")
    with open(log_path, "a", encoding="utf-8") as log_file:
        subprocess.Popen(
            cmd,
            stdout=log_file,
            stderr=subprocess.STDOUT,
            stdin=subprocess.DEVNULL,
            start_new_session=True,
        )


def _emulator_ready_for_appium(serial: str) -> bool:
    """boot_completed 还不够，Appium 会立刻跑 settings/pm，设备必须能稳定执行 shell。"""
    if _device_adb_status(serial) != "device":
        return False
    boot = run_adb_command(
        ["-s", serial, "shell", "getprop", "sys.boot_completed"],
        timeout=10,
    )
    if not (boot["success"] and boot["stdout"].strip() == "1"):
        return False
    settings = run_adb_command(
        ["-s", serial, "shell", "settings", "get", "global", "hidden_api_policy"],
        timeout=10,
    )
    if not settings["success"]:
        return False
    stderr = settings.get("stderr") or ""
    if isinstance(stderr, bytes):
        stderr = stderr.decode("utf-8", errors="replace")
    if "offline" in stderr.lower():
        return False
    return True


def _wait_for_emulator_boot(serial: str, timeout: int, stable_checks: int = 3) -> None:
    deadline = time.time() + timeout
    last_log = 0.0
    ready_hits = 0
    while time.time() < deadline:
        now = time.time()
        if now - last_log >= 10:
            remaining = int(deadline - now)
            logger.info(f"Waiting for emulator {serial} to boot... ({remaining}s left)")
            last_log = now
        if _emulator_ready_for_appium(serial):
            ready_hits += 1
            if ready_hits >= stable_checks:
                logger.info(f"Emulator {serial} adb/settings stayed ready for {stable_checks} checks")
                return
        else:
            ready_hits = 0
        time.sleep(2)
    raise RuntimeError(f"Emulator {serial} did not become ready within {timeout}s")
