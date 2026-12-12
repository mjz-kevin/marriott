#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Allure 多轮结果自动合并与报告生成脚本 (零参数版)
- 输入源: 自动扫描 ./allure-results-all 目录下的所有子文件夹 (allure-results-1, allure-results-2...)
- 中间合并目录: ./allure-results-merged
- 最终报告路径: ./allure-report
"""

import os
import re
import sys
import shutil
import subprocess
from pathlib import Path
from tests.settings import SETTINGS
# ================= 默认配置 =================

BASE_INPUT_DIR = SETTINGS.path.project.joinpath("allure-results-all")
MERGED_RESULTS_DIR = SETTINGS.path.project.joinpath("allure-results-merged")
FINAL_REPORT_DIR = SETTINGS.path.project.joinpath("allure-report")
# ============================================


def natural_sort_key(path: Path):
    """自然排序键，确保 allure-results-2 排在 allure-results-10 之前"""
    return [int(text) if text.isdigit() else text.lower() for text in re.split(r"(\d+)", path.name)]


def get_sub_result_dirs(base_dir: Path) -> list[Path]:
    """获取 base_dir 下所有包含结果文件的子目录"""
    if not base_dir.exists():
        print(f"❌ 根目录不存在: {base_dir.resolve()}")
        return []

    # 扫描所有子目录并按自然顺序排序
    sub_dirs = [d for d in base_dir.iterdir() if d.is_dir()]
    sub_dirs.sort(key=natural_sort_key)
    return sub_dirs


def merge_results(sub_dirs: list[Path], target_dir: Path) -> int:
    """将所有子目录下的测试结果和附件合并到目标目录"""
    if target_dir.exists():
        shutil.rmtree(target_dir)
    target_dir.mkdir(parents=True, exist_ok=True)

    total_files = 0
    print(f"📦 发现 {len(sub_dirs)} 个结果目录，开始合并:")
    for idx, s_dir in enumerate(sub_dirs, 1):
        file_count = 0
        for item in s_dir.iterdir():
            if item.is_file():
                dest_file = target_dir / item.name
                shutil.copy2(item, dest_file)
                file_count += 1
                total_files += 1
        print(f"  [{idx}] 已合并 {s_dir.name} ({file_count} 个文件)")

    print(f"✅ 合并完成！共收集 {total_files} 个文件至: {target_dir.resolve()}\n")
    return total_files


def generate_report(results_dir: Path, report_dir: Path):
    """调用 allure 命令行生成 HTML 报告"""
    print("=" * 60)
    print("📊 正在生成最终聚合 Allure 报告...")
    print("=" * 60)

    try:
        cmd = ["allure", "generate", str(results_dir), "-o", str(report_dir), "--clean"]
        subprocess.run(cmd, check=True)
        print(f"\n🎉 报告生成成功！")
        print(f"📁 报告路径: {report_dir.resolve()}")
        print(f"💡 可直接运行查看: allure open {report_dir}")
    except FileNotFoundError:
        print("❌ 未检测到系统中的 'allure' 命令行工具，请确认已安装并在系统环境变量 PATH 中。")
    except subprocess.CalledProcessError as e:
        print(f"❌ 生成报告失败: {e}")


def main():
    print(f"🔍 正在扫描 '{BASE_INPUT_DIR}' 目录下的所有测试结果...")
    sub_dirs = get_sub_result_dirs(BASE_INPUT_DIR)

    if not sub_dirs:
        print(f"⚠️ 在 '{BASE_INPUT_DIR}' 下未找到任何子目录，请确认目录结构！")
        sys.exit(1)

    # 1. 合并所有轮次的结果
    total_files = merge_results(sub_dirs, MERGED_RESULTS_DIR)
    if total_files == 0:
        print("⚠️ 所有子目录下均无结果文件，终止生成报告。")
        sys.exit(1)

    # 2. 生成最终报告
    generate_report(MERGED_RESULTS_DIR, FINAL_REPORT_DIR)


if __name__ == "__main__":
    main()