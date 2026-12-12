#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Allure 用例爬取与 pytest-bdd 精准重跑工具
"""

import os
import sys
import re
import json
import subprocess
import argparse
from pathlib import Path


def find_actual_file_path(module_file_name: str, search_root: Path = Path(".")) -> str | None:
    """寻找真实的 .py 测试文件路径"""
    normalized_target = module_file_name.replace("\\", "/").lstrip("/")

    # 1. 直接匹配
    if Path(normalized_target).exists():
        return normalized_target

    # 2. 常见 tests/ 前缀补全
    test_prefix = Path("tests") / normalized_target
    if test_prefix.exists():
        return str(test_prefix)

    # 3. 递归遍历搜索
    target_name = Path(normalized_target).name
    for file in search_root.rglob(target_name):
        posix_found = file.as_posix()
        if posix_found.endswith(normalized_target):
            return posix_found

    return None


def extract_node_info(data: dict) -> dict | None:
    """
    针对 pytest-bdd 结构提取真实的测试文件路径、函数名及 BDD 元数据
    """
    full_name = data.get("fullName", "")
    name = data.get("name", "")
    status = data.get("status", "unknown")

    # 提取 Feature 和 Story 标签（pytest-bdd 专属元数据）
    labels = data.get("labels", [])
    feature_name = next((l["value"] for l in labels if l.get("name") == "feature"), "未知 Feature")
    story_name = next((l["value"] for l in labels if l.get("name") == "story"), name)

    # 1. 从 fullName 解析 module 和 function
    # 典型格式: "tests.test_booking#test_user_booking" 或 "tests/test_booking.py::test_user_booking"
    if "#" in full_name:
        module_part, func_part = full_name.split("#", 1)
    elif "::" in full_name:
        module_part, func_part = full_name.split("::", 1)
    else:
        module_part, func_part = full_name, ""

    # 清理并拼接真实的 Python 文件路径
    py_file_rel = module_part.replace(".", "/").rstrip("/") + ".py"
    real_file = find_actual_file_path(py_file_rel)

    # 如果通过 module 找不到，尝试直接使用 fullName 中的路径信息
    if not real_file:
        match_py = re.search(r"([\w/\\]+\.py)", full_name)
        if match_py:
            real_file = find_actual_file_path(match_py.group(1))

    # 2. 提取 Python 测试函数名 (排除参数化带来的中括号部分)
    func_name = ""
    if func_part:
        func_match = re.match(r"^([a-zA-Z0-9_]+)", func_part)
        func_name = func_match.group(1) if func_match else func_part
    else:
        # 兜底：如果 fullName 没带函数名，尝试从 name 中截取
        func_match = re.match(r"^(test_[a-zA-Z0-9_]+)", name)
        if func_match:
            func_name = func_match.group(1)

    node_id = f"{real_file}::{func_name}" if (real_file and func_name) else None

    return {
        "node_id": node_id,
        "file": real_file or py_file_rel,
        "func": func_name or "未识别函数",
        "scenario": story_name,
        "feature": feature_name,
        "status": status,
        "uuid": data.get("uuid", ""),
    }


def scan_all_cases(results_dir: str):
    """
    扫描 allure-results 目录中的所有测试用例数据
    """
    results_path = Path(results_dir)
    if not results_path.exists():
        print(f"[错误] 目录不存在: {results_dir}")
        return []

    all_cases = []
    seen_uuids = set()

    for file_path in sorted(results_path.glob("*-result.json")):
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                data = json.load(f)

            uuid = data.get("uuid")
            if uuid and uuid in seen_uuids:
                continue
            if uuid:
                seen_uuids.add(uuid)

            case_info = extract_node_info(data)
            if case_info:
                all_cases.append(case_info)

        except Exception as e:
            print(f"[警告] 解析异常 {file_path.name}: {e}")

    return all_cases


def print_case_summary(all_cases: list[dict]):
    """
    整齐格式化打印爬取到的全部用例
    """
    status_icons = {
        "passed": "✅ PASSED",
        "failed": "❌ FAILED",
        "broken": "💥 BROKEN",
        "skipped": "⚠️ SKIPPED",
        "unknown": "❓ UNKNOWN"
    }

    print("\n" + "=" * 90)
    print(f"📋 共爬取到 {len(all_cases)} 条测试用例详细清单 (pytest-bdd):")
    print("=" * 90)

    # 统计分类
    counts = {}
    for c in all_cases:
        st = c["status"]
        counts[st] = counts.get(st, 0) + 1

    for idx, c in enumerate(all_cases, 1):
        st_icon = status_icons.get(c["status"], c["status"].upper())
        print(f"[{idx:03d}] {st_icon:<10} | Feature : {c['feature']}")
        print(f"      Scenario: {c['scenario']}")
        print(f"      NodeID  : {c['node_id'] if c['node_id'] else '[⚠️ 无法定位到有效 nodeid]'}")
        print("-" * 90)

    print("\n📊 状态汇总统计:")
    for st, count in sorted(counts.items()):
        print(f"  • {status_icons.get(st, st)}: {count} 条")
    print("=" * 90 + "\n")


def interactive_skip_selection(failed_cases: list[dict]) -> list[str]:
    """
    打印失败用例编号并交互式输入跳过项，返回最终保留重跑的 node_ids
    """
    status_icons = {"failed": "❌ FAILED", "broken": "💥 BROKEN"}

    print("\n" + "=" * 90)
    print(f"🔍 检测到 {len(failed_cases)} 条失败/异常用例，请选择需要跳过 (Skip) 的用例：")
    print("=" * 90)

    for idx, c in enumerate(failed_cases, 1):
        st_icon = status_icons.get(c["status"], c["status"].upper())
        print(f"  [{idx}] {st_icon:<10} | Feature : {c['feature']}")
        print(f"        Scenario: {c['scenario']}")
        print(f"        NodeID  : {c['node_id']}")
        print("-" * 90)

    print("\n👉 输入说明:")
    print("   - 输入编号表示跳过，支持单个或多个，如: '1' 或 '1, 3' 或 '1 2' 或区间 '1-3'")
    print("   - 直接按【回车】表示不跳过任何用例，全部重跑")
    print("=" * 90)

    user_input = input("请输入要跳过的用例编号 (回车直接重跑全部): ").strip()

    if not user_input:
        print("💡 未输入跳过编号，将重跑所有失败用例。")
        return [c["node_id"] for c in failed_cases]

    # 解析输入的编号
    skip_indices = set()
    tokens = re.split(r"[,，\s]+", user_input)
    for token in tokens:
        if not token:
            continue
        # 支持区间格式，如 1-3
        range_match = re.match(r"^(\d+)-(\d+)$", token)
        if range_match:
            start, end = int(range_match.group(1)), int(range_match.group(2))
            for i in range(min(start, end), max(start, end) + 1):
                if 1 <= i <= len(failed_cases):
                    skip_indices.add(i)
        elif token.isdigit():
            i = int(token)
            if 1 <= i <= len(failed_cases):
                skip_indices.add(i)
            else:
                print(f"⚠️ 编号 [{i}] 超出范围 (1-{len(failed_cases)})，已忽略")
        else:
            print(f"⚠️ 无法识别的输入: '{token}'，已忽略")

    final_node_ids = []
    print("\n" + "-" * 60)
    for idx, c in enumerate(failed_cases, 1):
        if idx in skip_indices:
            print(f"⏭️  [已跳过] [{idx}] {c['scenario']} ({c['node_id']})")
        else:
            final_node_ids.append(c["node_id"])
    print("-" * 60)

    return final_node_ids


def run_pytest(node_ids: list[str], results_dir: str, extra_args: list[str] = None):
    """执行 pytest nodeid 精准重跑"""
    cmd = [
        sys.executable, "-m", "pytest",
        *node_ids,
        f"--alluredir={results_dir}",
        "-v"
    ]

    if extra_args:
        cmd.extend(extra_args)

    print("\n" + "=" * 60)
    print(f"🚀 开始精准重跑 {len(node_ids)} 条用例...")
    print(f"执行命令:\n{' '.join(cmd)}")
    print("=" * 60 + "\n")

    result = subprocess.run(cmd)
    return result.returncode


def generate_allure_report(results_dir: str, report_dir: str):
    """刷新/生成 Allure 报告"""
    print("\n" + "=" * 60)
    print("📊 正在刷新 Allure 报告...")
    print("=" * 60)
    try:
        subprocess.run(
            ["allure", "generate", results_dir, "-o", report_dir, "--clean"],
            check=True
        )
        print(f"✅ 报告生成成功: {os.path.abspath(report_dir)}")
        print(f"💡 运行 'allure open {report_dir}' 查看重跑与 Retries 结果")
    except Exception as e:
        print(f"⚠️ 生成报告异常: {e}")


def main():
    parser = argparse.ArgumentParser(description="Allure + pytest-bdd 失败用例精准重跑与检查工具")
    parser.add_argument("-d", "--results-dir", default="./allure-results", help="Allure results 目录")
    parser.add_argument("-o", "--report-dir", default="./allure-report", help="Allure 报告输出目录")
    parser.add_argument("--list-only", action="store_true", help="仅爬取并打印所有用例列表，不执行重跑")
    parser.add_argument("--no-report", action="store_true", help="重跑后不自动重新生成 HTML 报告")
    parser.add_argument("--skip", action="store_true", help="交互式选择需要跳过的失败用例编号")
    parser.add_argument("-a", "--pytest-args", nargs=argparse.REMAINDER, default=[], help="传递给 pytest 的额外参数")

    args = parser.parse_args()

    print(f"🔍 正在从 '{args.results_dir}' 扫描解析用例...")
    all_cases = scan_all_cases(args.results_dir)

    if not all_cases:
        print("⚠️ 未扫描到任何测试结果文件 (*-result.json)")
        sys.exit(0)

    # 1. 打印爬取到的全部用例详情
    print_case_summary(all_cases)

    if args.list_only:
        print("💡 当前为 --list-only 模式，已完成用例爬取展示，退出运行。")
        sys.exit(0)

    # 2. 筛选状态为 failed / broken 的用例（保留场景、Feature等信息供交互识别）
    failed_cases_dict = {}
    for c in all_cases:
        if c["status"] in ["failed", "broken"] and c["node_id"]:
            # 使用 node_id 去重，保留最新状态
            failed_cases_dict[c["node_id"]] = c

    failed_cases = sorted(failed_cases_dict.values(), key=lambda x: x["node_id"])

    if not failed_cases:
        print("🎉 未扫描到 failed / broken 用例，无需重跑！")
        sys.exit(0)

    # 3. 决定最终要重跑的 node_ids
    if args.skip:
        to_run_node_ids = interactive_skip_selection(failed_cases)
    else:
        to_run_node_ids = [c["node_id"] for c in failed_cases]

    if not to_run_node_ids:
        print("⚠️ 所有失败用例均已被跳过，本次没有需要重跑的用例。")
        sys.exit(0)

    print(f"\n🎯 准备重跑 {len(to_run_node_ids)} 条用例:")
    for idx, nid in enumerate(to_run_node_ids, 1):
        print(f"  [{idx}] {nid}")

    # 4. 执行重跑
    run_pytest(to_run_node_ids, args.results_dir, args.pytest_args)

    # 5. 生成报告
    if not args.no_report:
        generate_allure_report(args.results_dir, args.report_dir)


if __name__ == "__main__":
    main()