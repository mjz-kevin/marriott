import os
import json
import glob
import re
from datetime import datetime
from collections import defaultdict
from typing import Dict, List, Any, Optional

import requests
import urllib3

# 禁用因 verify=False 产生的 SSL 告警信息
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)


class AllureMultiRoundParser:
    def __init__(
            self,
            target_path: str,
            jira_base_url: str = "https://marriottcloud.atlassian.net/browse/",
            confluence_base_url: str = "https://marriottcloud.atlassian.net/wiki"
    ):
        self.path = os.path.abspath(target_path)
        self.jira_base_url = jira_base_url.rstrip("/") + "/"
        self.confluence_base_url = confluence_base_url.rstrip("/")
        self.status_icons = {
            "passed": "🟢 Passed",
            "failed": "🔴 Failed",
            "broken": "🟡 Broken",
            "skipped": "⚪ Skipped",
            "unknown": "⚪ Unknown"
        }

    def _format_suite_link(self, suite_name: str) -> str:
        """如果 Suite 名称是 Jira Issue Key 格式（如 CNAPP-267），自动加上 Jira 超链接"""
        if re.match(r"^[A-Z0-9]+-\d+$", suite_name.strip()):
            return f"[{suite_name}]({self.jira_base_url}{suite_name})"
        return suite_name

    def _extract_runs(self) -> List[Dict[str, Any]]:
        """从 allure-results 或 allure-report 中提取所有单次运行记录"""
        raw_runs = []

        report_tc_dir = os.path.join(self.path, "data", "test-cases")
        if os.path.exists(report_tc_dir):
            files = [os.path.join(report_tc_dir, f) for f in os.listdir(report_tc_dir) if f.endswith(".json")]
            for file_path in files:
                try:
                    with open(file_path, "r", encoding="utf-8") as f:
                        data = json.load(f)
                        suite = self._get_suite_name(
                            data.get("extra", {}).get("categories", []) or data.get("labels", []))

                        main_run = self._format_run_item(data, suite)
                        raw_runs.append(main_run)

                        retries = data.get("retries", [])
                        for retry in retries:
                            retry_run = self._format_run_item(retry, suite, fallback_name=data.get("name"))
                            raw_runs.append(retry_run)
                except Exception as e:
                    print(f"⚠️ 解析报告文件失败 {file_path}: {e}")
            return raw_runs

        result_files = glob.glob(os.path.join(self.path, "*-result.json"))
        for file_path in result_files:
            try:
                with open(file_path, "r", encoding="utf-8") as f:
                    data = json.load(f)
                    suite = self._get_suite_name(data.get("labels", []))
                    raw_runs.append(self._format_run_item(data, suite))
            except Exception as e:
                print(f"⚠️ 解析结果文件失败 {file_path}: {e}")

        return raw_runs

    def _get_suite_name(self, labels: list) -> str:
        suite = "Default Suite"
        for label in labels:
            if isinstance(label, dict):
                name = label.get("name")
                val = label.get("value")
                if name == "suite" and val:
                    return val
                elif name == "parentSuite" and suite == "Default Suite" and val:
                    suite = val
                elif name == "feature" and suite == "Default Suite" and val:
                    suite = val
        return suite

    def _format_run_item(self, data: dict, suite: str, fallback_name: str = "") -> dict:
        start = data.get("start") or data.get("time", {}).get("start", 0)
        stop = data.get("stop") or data.get("time", {}).get("stop", 0)
        duration = round(((stop - start) / 1000), 2) if (stop and start) else 0.0

        status = data.get("status", "unknown").lower()
        status_details = data.get("statusDetails") or {}
        message = status_details.get("message") or data.get("statusMessage") or ""

        history_id = data.get("historyId") or data.get("fullName") or f"{suite}_{data.get('name', fallback_name)}"

        return {
            "history_id": history_id,
            "suite": suite,
            "name": data.get("name") or fallback_name or "Unnamed Test",
            "fullName": data.get("fullName", ""),
            "status": status,
            "start": start,
            "stop": stop,
            "duration": duration,
            "message": message
        }

    def parse(self) -> Dict[str, Any]:
        raw_runs = self._extract_runs()
        cases_dict = defaultdict(list)
        for run in raw_runs:
            cases_dict[run["history_id"]].append(run)

        suites_data = defaultdict(list)
        max_rounds = 1

        for history_id, runs in cases_dict.items():
            runs.sort(key=lambda x: x["start"])

            if len(runs) > max_rounds:
                max_rounds = len(runs)

            suite_name = runs[-1]["suite"]
            test_name = runs[-1]["name"]
            final_run = runs[-1]
            final_status = final_run["status"]

            is_direct_pass = (len(runs) == 1 and final_status == "passed")
            is_flaky = (len(runs) > 1 and final_status == "passed" and any(
                r["status"] in ["failed", "broken"] for r in runs[:-1]))

            suites_data[suite_name].append({
                "name": test_name,
                "fullName": final_run["fullName"],
                "runs": runs,
                "total_rounds": len(runs),
                "final_status": final_status,
                "is_direct_pass": is_direct_pass,
                "is_flaky": is_flaky,
                "final_duration": final_run["duration"],
                "message": final_run["message"] if final_status in ["failed", "broken"] else (
                    "(前期失败，重试后通过)" if is_flaky else "")
            })

        return {
            "total_cases": len(cases_dict),
            "max_rounds": max_rounds,
            "suites": suites_data
        }

    def generate_markdown(self) -> str:
        """生成 Markdown 格式文本（已删除 Mermaid 饼图）"""
        parsed = self.parse()
        suites = parsed["suites"]
        max_rounds = parsed["max_rounds"]
        total_cases = parsed["total_cases"]

        if total_cases == 0:
            return "⚠️ 未在指定目录下解析到任何 Allure 测试结果，请检查路径。"

        passed_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "passed")
        failed_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "failed")
        broken_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "broken")
        skipped_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "skipped")
        flaky_cases = sum(1 for cases in suites.values() for c in cases if c["is_flaky"])
        pass_rate = round((passed_cases / total_cases * 100), 2) if total_cases else 0.0

        md = []
        md.append("# 📊 自动化测试多轮执行汇总报告")
        md.append(f"**生成时间**：{datetime.now().strftime('%Y-%m-%d %H:%M:%S')}  ")
        md.append(f"**总轮数**：共检测到最高 `{max_rounds}` 轮执行  ")
        md.append(
            f"**最终判定**：{'🟢 全部通过' if (failed_cases + broken_cases == 0) else '🔴 存在失败'}（最终通过率：**{pass_rate}%**）\n")

        # 1. 总体指标概览（移除 Mermaid）
        md.append("## 1. 总体指标概览与分布\n")
        md.append("| 指标 | 数量 | 占比 / 备注 |")
        md.append("| :--- | :---: | :--- |")
        md.append(f"| **总用例数 (去重)** | `{total_cases}` | - |")
        md.append(f"| 🟢 **最终 Passed** | `{passed_cases}` | **{pass_rate}%** (其中重试通过 `{flaky_cases}` 例) |")
        md.append(
            f"| 🔴 **最终 Failed** | `{failed_cases}` | {round(failed_cases / total_cases * 100, 1) if total_cases else 0.0}% |")
        md.append(
            f"| 🟡 **最终 Broken** | `{broken_cases}` | {round(broken_cases / total_cases * 100, 1) if total_cases else 0.0}% |")
        md.append(
            f"| ⚪ **最终 Skipped** | `{skipped_cases}` | {round(skipped_cases / total_cases * 100, 1) if total_cases else 0.0}% |")

        # 2. Suite 概览
        md.append("\n## 2. Suite 概览统计\n")
        md.append("| Suite (Jira Issue) | 总用例数 | 最终 Passed | 最终 Failed/Broken | 最终 Skipped | 通过率 |")
        md.append("| :--- | :---: | :---: | :---: | :---: | :---: |")
        for suite_name, cases in sorted(suites.items()):
            s_total = len(cases)
            s_pass = sum(1 for c in cases if c["final_status"] == "passed")
            s_fail = sum(1 for c in cases if c["final_status"] in ["failed", "broken"])
            s_skip = sum(1 for c in cases if c["final_status"] == "skipped")
            s_rate = round((s_pass / s_total * 100), 1) if s_total else 0.0
            suite_link = self._format_suite_link(suite_name)
            md.append(f"| {suite_link} | `{s_total}` | 🟢 {s_pass} | 🔴 {s_fail} | ⚪ {s_skip} | **{s_rate}%** |")

        # 3. 按 Suite 详细用例清单
        md.append("\n## 3. 详细测试用例清单 (按 Suite 分组)\n")

        for suite_name, cases in sorted(suites.items()):
            suite_link = self._format_suite_link(suite_name)
            md.append(f"### 📁 Suite: {suite_link}\n")

            headers = ["用例名称"]
            aligns = [":---"]
            for r in range(1, max_rounds + 1):
                headers.append(f"第 {r} 轮")
                aligns.append(":---:")
            headers.extend(["最终结果", "耗时(s)", "错误信息 / 备注"])
            aligns.extend([":---:", ":---:", ":---"])

            md.append("| " + " | ".join(headers) + " |")
            md.append("| " + " | ".join(aligns) + " |")

            for c in cases:
                row = [f"`{c['name']}`"]

                runs = c["runs"]
                for r_idx in range(max_rounds):
                    if r_idx < len(runs):
                        run_status = runs[r_idx]["status"]
                        row.append(self.status_icons.get(run_status, run_status))
                    else:
                        row.append("-")

                final_status_text = self.status_icons.get(c["final_status"], c["final_status"])
                if c["is_flaky"]:
                    final_status_text = "🟢 Passed *(Flaky)*"
                row.append(final_status_text)

                row.append(f"`{c['final_duration']}s`")

                msg = (c["message"] or "-").replace("\n", " ").replace("|", "\\|").strip()
                if len(msg) > 100:
                    msg = msg[:100] + "..."
                row.append(msg)

                md.append("| " + " | ".join(row) + " |")
            md.append("")

        return "\n".join(md)

    def generate_confluence_storage_xhtml(self) -> str:
        """生成 Confluence 原生 Storage Format (XHTML)"""
        parsed = self.parse()
        suites = parsed["suites"]
        max_rounds = parsed["max_rounds"]
        total_cases = parsed["total_cases"]

        passed_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "passed")
        failed_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "failed")
        broken_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "broken")
        skipped_cases = sum(1 for cases in suites.values() for c in cases if c["final_status"] == "skipped")
        flaky_cases = sum(1 for cases in suites.values() for c in cases if c["is_flaky"])
        pass_rate = round((passed_cases / total_cases * 100), 2) if total_cases else 0.0

        html = []
        html.append("<h1>📊 自动化测试多轮执行汇总报告</h1>")
        html.append(f"<p><strong>生成时间</strong>：{datetime.now().strftime('%Y-%m-%d %H:%M:%S')}<br/>")
        html.append(f"<strong>总轮数</strong>：共检测到最高 <code>{max_rounds}</code> 轮执行<br/>")
        html.append(
            f"<strong>最终判定</strong>：{'🟢 全部通过' if (failed_cases + broken_cases == 0) else '🔴 存在失败'}（最终通过率：<strong>{pass_rate}%</strong>）</p>")

        # 1. 总体指标概览
        html.append("<h2>1. 总体指标概览与分布</h2>")
        html.append("<table><tbody>")
        html.append("<tr><th>指标</th><th>数量</th><th>占比 / 备注</th></tr>")
        html.append(f"<tr><td><strong>总用例数 (去重)</strong></td><td><code>{total_cases}</code></td><td>-</td></tr>")
        html.append(
            f"<tr><td>🟢 <strong>最终 Passed</strong></td><td><code>{passed_cases}</code></td><td><strong>{pass_rate}%</strong> (其中重试通过 <code>{flaky_cases}</code> 例)</td></tr>")
        html.append(
            f"<tr><td>🔴 <strong>最终 Failed</strong></td><td><code>{failed_cases}</code></td><td>{round(failed_cases / total_cases * 100, 1) if total_cases else 0.0}%</td></tr>")
        html.append(
            f"<tr><td>🟡 <strong>最终 Broken</strong></td><td><code>{broken_cases}</code></td><td>{round(broken_cases / total_cases * 100, 1) if total_cases else 0.0}%</td></tr>")
        html.append(
            f"<tr><td>⚪ <strong>最终 Skipped</strong></td><td><code>{skipped_cases}</code></td><td>{round(skipped_cases / total_cases * 100, 1) if total_cases else 0.0}%</td></tr>")
        html.append("</tbody></table>")

        # 2. Suite 概览
        html.append("<h2>2. Suite 概览统计</h2>")
        html.append("<table><tbody>")
        html.append(
            "<tr><th>Suite (Jira Issue)</th><th>总用例数</th><th>最终 Passed</th><th>最终 Failed/Broken</th><th>最终 Skipped</th><th>通过率</th></tr>")
        for suite_name, cases in sorted(suites.items()):
            s_total = len(cases)
            s_pass = sum(1 for c in cases if c["final_status"] == "passed")
            s_fail = sum(1 for c in cases if c["final_status"] in ["failed", "broken"])
            s_skip = sum(1 for c in cases if c["final_status"] == "skipped")
            s_rate = round((s_pass / s_total * 100), 1) if s_total else 0.0

            if re.match(r"^[A-Z0-9]+-\d+$", suite_name.strip()):
                suite_cell = f'<a href="{self.jira_base_url}{suite_name}">{suite_name}</a>'
            else:
                suite_cell = suite_name

            html.append(
                f"<tr><td>{suite_cell}</td><td><code>{s_total}</code></td><td>🟢 {s_pass}</td><td>🔴 {s_fail}</td><td>⚪ {s_skip}</td><td><strong>{s_rate}%</strong></td></tr>")
        html.append("</tbody></table>")

        # 3. 详细测试用例清单
        html.append("<h2>3. 详细测试用例清单 (按 Suite 分组)</h2>")
        for suite_name, cases in sorted(suites.items()):
            if re.match(r"^[A-Z0-9]+-\d+$", suite_name.strip()):
                suite_title = f'<a href="{self.jira_base_url}{suite_name}">{suite_name}</a>'
            else:
                suite_title = suite_name

            html.append(f"<h3>📁 Suite: {suite_title}</h3>")
            html.append("<table><tbody>")
            round_headers = "".join([f"<th>第 {r} 轮</th>" for r in range(1, max_rounds + 1)])
            html.append(
                f"<tr><th>用例名称</th>{round_headers}<th>最终结果</th><th>耗时(s)</th><th>错误信息 / 备注</th></tr>")

            for c in cases:
                round_tds = []
                runs = c["runs"]
                for r_idx in range(max_rounds):
                    if r_idx < len(runs):
                        run_status = runs[r_idx]["status"]
                        round_tds.append(f"<td>{self.status_icons.get(run_status, run_status)}</td>")
                    else:
                        round_tds.append("<td>-</td>")

                final_status_text = self.status_icons.get(c["final_status"], c["final_status"])
                if c["is_flaky"]:
                    final_status_text = "🟢 Passed <em>(Flaky)</em>"

                msg = (c["message"] or "-").replace("<", "&lt;").replace(">", "&gt;").strip()
                if len(msg) > 100:
                    msg = msg[:100] + "..."

                html.append(
                    f"<tr><td><code>{c['name']}</code></td>{''.join(round_tds)}<td>{final_status_text}</td><td><code>{c['final_duration']}s</code></td><td>{msg}</td></tr>")
            html.append("</tbody></table>")

        return "".join(html)

    def update_confluence_page(
            self,
            page_id: str,
            email: str,
            api_token: str,
            title: Optional[str] = None,
            verify_ssl: bool = False
    ) -> bool:
        """使用 requests 库直接更新 Confluence 页面，支持忽略企业 SSL 根证书校验"""
        auth = (email, api_token)
        headers = {
            "Accept": "application/json",
            "Content-Type": "application/json",
            "User-Agent": "Mozilla/5.0"
        }

        # 1. 获取页面当前最新版本号和标题
        get_url = f"{self.confluence_base_url}/rest/api/content/{page_id}?expand=version,title"
        try:
            res = requests.get(get_url, headers=headers, auth=auth, verify=verify_ssl, timeout=30)
            if res.status_code != 200:
                print(f"❌ 读取 Confluence 页面失败: HTTP {res.status_code} - {res.text}")
                return False
            page_data = res.json()
        except Exception as e:
            print(f"❌ 请求 Confluence 出现异常: {e}")
            return False

        current_version = page_data.get("version", {}).get("number", 1)
        page_title = title or page_data.get("title", "Android Test Report")
        storage_value = self.generate_confluence_storage_xhtml()

        # 2. 提交更新请求
        put_url = f"{self.confluence_base_url}/rest/api/content/{page_id}"
        payload = {
            "id": page_id,
            "type": "page",
            "title": page_title,
            "body": {
                "storage": {
                    "value": storage_value,
                    "representation": "storage"
                }
            },
            "version": {
                "number": current_version + 1,
                "message": f"Auto-updated by AllureMultiRoundParser on {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}"
            }
        }

        try:
            update_res = requests.put(put_url, json=payload, headers=headers, auth=auth, verify=verify_ssl, timeout=30)
            if update_res.status_code in [200, 201]:
                print(f"🎉 Confluence 页面更新成功！Page ID: {page_id}, 最新版本: {current_version + 1}")
                return True
            else:
                print(f"❌ 更新 Confluence 页面失败: HTTP {update_res.status_code} - {update_res.text}")
                return False
        except Exception as e:
            print(f"❌ 发送更新请求时异常: {e}")
            return False


if __name__ == "__main__":
    target_dir = "/Users/jzhan720/Desktop/repo/marriott/automation-test-app/allure-results-merged"
    jira_base_url = "https://marriottcloud.atlassian.net/browse/"
    confluence_base_url = "https://marriottcloud.atlassian.net/wiki"

    if os.path.exists(target_dir):
        parser = AllureMultiRoundParser(
            target_path=target_dir,
            jira_base_url=jira_base_url,
            confluence_base_url=confluence_base_url
        )

        # 1. 本地保存干净版 Markdown (无 Mermaid)
        markdown_text = parser.generate_markdown()
        output_file = "confluence_test_report.md"
        with open(output_file, "w", encoding="utf-8") as f:
            f.write(markdown_text)
        print(f"✅ Markdown 生成成功！文件保存在: {output_file}")

        # 2. [可选] 如需一键推送到 Confluence，取消下方注释并填入你的账号与 API Token 即可：
        page_id = "4335998767"  # 目标 Confluence 页面 ID
        ATLASSIAN_EMAIL = "james.zhang3@marriott.com"
        ATLASSIAN_API_TOKEN = 'os.getenv("ATLASSIAN_API_TOKEN", "")'
        assert ATLASSIAN_API_TOKEN, 'Need ATLASSIAN_API_TOKEN'
        print(ATLASSIAN_API_TOKEN)
        parser.update_confluence_page(page_id=page_id, email=ATLASSIAN_EMAIL, api_token=ATLASSIAN_API_TOKEN)

    else:
        print(f"❌ 目录不存在: {target_dir}")
