"use strict";
// Marriott MCP Gateway portal. The token lives only in this page's memory (never localStorage).

const TOOLS = {
  atlassian: { name: "Atlassian", sub: "Jira + Confluence", on: true,
    fields: [["email", "Atlassian 账号邮箱", "text"], ["api_token", "API Token", "password"]],
    link: ["https://id.atlassian.com/manage-profile/security/api-tokens", "创建 Atlassian API Token"] },
  harness: { name: "Harness", sub: "marriott.harness.io", on: true,
    fields: [["account_id", "Account ID", "text"], ["api_key", "API Key（pat.xxx）", "password"]],
    link: ["https://marriott.harness.io/ng/account", "Harness → 头像 → My API Keys"] },
  github: { name: "GitHub", sub: "git.marriott.com", on: false,
    fields: [["token", "Personal Access Token", "password"]],
    link: ["https://git.marriott.com/settings/tokens", "创建 GHES PAT（repo, read:user）"] },
  figma: { name: "Figma", sub: "figma.com", on: false,
    fields: [["token", "Personal Access Token", "password"]],
    link: ["https://www.figma.com/settings", "Figma → Settings → Personal access tokens"] },
};

const $ = (id) => document.getElementById(id);
const state = { token: null, cfg: null, mcpUrl: "/mcp" };

function el(tag, attrs = {}, ...kids) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === "class") e.className = v; else if (k === "text") e.textContent = v; else e.setAttribute(k, v);
  }
  for (const k of kids) e.append(k);
  return e;
}

function step(n) {
  for (let i = 1; i <= 5; i++) $("s" + i).className = i < n ? "done" : i === n ? "on" : "";
}

function msg(id, text, ok) {
  const m = $(id); m.textContent = text; m.className = "msg " + (ok === undefined ? "" : ok ? "ok" : "bad");
}

function renderTools() {
  const box = $("tools");
  for (const [key, t] of Object.entries(TOOLS)) {
    const cb = el("input", { type: "checkbox", id: "on_" + key });
    cb.checked = t.on;
    const card = el("div", { class: "tool" + (t.on ? "" : " off"), id: "tool_" + key });
    cb.addEventListener("change", () => { card.classList.toggle("off", !cb.checked); setStatus(key, ""); });
    const head = el("div", { class: "tool-head" }, cb, el("b", { text: t.name }), el("small", { text: t.sub }),
      el("span", { class: "st", id: "st_" + key }));
    const fields = el("div", { class: "fields" });
    const row = el("div", { class: "row" });
    for (const [f, label, type] of t.fields) {
      row.append(el("label", { text: label },
        el("input", { type, id: `f_${key}_${f}`, autocomplete: "off", spellcheck: "false" })));
    }
    fields.append(row, el("a", { href: t.link[0], target: "_blank", rel: "noopener noreferrer", text: "↗ " + t.link[1] }));
    card.append(head, fields);
    box.append(card);
  }
  // Atlassian email defaults to the identity email.
  $("email").addEventListener("input", () => {
    const a = $("f_atlassian_email");
    if (!a.dataset.touched) a.value = $("email").value;
  });
  $("f_atlassian_email").addEventListener("input", (e) => { e.target.dataset.touched = "1"; });
}

function setStatus(key, text, cls = "") {
  const s = $("st_" + key); s.textContent = text; s.className = "st " + cls;
}

function collect() {
  const creds = {};
  for (const [key, t] of Object.entries(TOOLS)) {
    if (!$("on_" + key).checked) continue;
    creds[key] = Object.fromEntries(t.fields.map(([f]) => [f, $(`f_${key}_${f}`).value.trim()]));
  }
  return creds;
}

async function api(path, body, token) {
  const headers = { "Content-Type": "application/json" };
  if (token) headers.Authorization = "Bearer " + token;
  const r = await fetch(path, { method: "POST", headers, body: JSON.stringify(body || {}) });
  let data = {};
  try { data = await r.json(); } catch { /* empty */ }
  return { ok: r.ok, status: r.status, data };
}

function describe(who) {
  return Object.values(who || {}).filter(Boolean).join(" · ");
}

function showResults(results) {
  for (const key of Object.keys(TOOLS)) {
    const r = results && results[key];
    if (!r) continue;
    setStatus(key, r.ok ? "✓ " + describe(r.as) : "✗ " + r.error, r.ok ? "ok" : "bad");
  }
}

async function onVerify() {
  const creds = collect();
  if (!Object.keys(creds).length) return msg("verifyMsg", "至少勾选一个工具", false);
  for (const k of Object.keys(creds)) setStatus(k, "校验中…", "run");
  $("btnVerify").disabled = true;
  try {
    const r = await api("portal/api/verify", { email: $("email").value.trim(), creds });
    if (!r.ok) return msg("verifyMsg", r.data.error || "HTTP " + r.status, false);
    showResults(r.data.results);
    const ok = Object.values(r.data.results).filter((x) => x.ok).length;
    msg("verifyMsg", `${ok}/${Object.keys(creds).length} 个凭证校验通过`, ok > 0);
    if (ok) step(3);
  } catch (e) { msg("verifyMsg", "请求失败：" + e.message, false); }
  finally { $("btnVerify").disabled = false; }
}

async function onIssue() {
  const creds = collect();
  if (!Object.keys(creds).length) return msg("issueMsg", "至少勾选一个工具", false);
  for (const k of Object.keys(creds)) setStatus(k, "校验中…", "run");
  $("btnIssue").disabled = true;
  msg("issueMsg", "校验并生成中…");
  try {
    const r = await api("portal/api/issue", {
      sub: $("sub").value.trim(), email: $("email").value.trim(), days: Number($("days").value) || 30, creds,
    });
    showResults(r.data.results);
    if (!r.ok) return msg("issueMsg", r.data.error || "HTTP " + r.status, false);
    state.token = r.data.token;
    state.cfg = r.data.mcp_json;
    // Clear secrets from the form once they are sealed.
    document.querySelectorAll("#tools input[type=password]").forEach((i) => { i.value = ""; });
    const kv = $("issuedKv"); kv.replaceChildren();
    const rows = [["用户", r.data.sub], ["邮箱", r.data.email], ["包含工具", r.data.bound.join(", ")],
                  ["过期时间", new Date(r.data.exp * 1000).toLocaleString()], ["长度", r.data.token.length + " 字符"]];
    for (const [k, v] of rows) kv.append(el("span", { text: k }), el("span", { text: v }));
    $("tokenBox").textContent = state.token;
    $("issued").classList.remove("hidden");
    $("cfgBox").textContent = JSON.stringify(state.cfg, null, 2);
    $("secInstall").classList.remove("hidden");
    $("secTest").classList.remove("hidden");
    msg("issueMsg", "Token 已生成；表单里的密钥已清空", true);
    step(4);
  } catch (e) { msg("issueMsg", "请求失败：" + e.message, false); }
  finally { $("btnIssue").disabled = false; }
}

async function copy(text, id) {
  try { await navigator.clipboard.writeText(text); msg(id, "已复制", true); }
  catch { msg(id, "复制失败，请手动选择复制", false); }
}

async function onInstall() {
  if (!state.token) return;
  const r = await api("portal/api/install", {}, state.token);
  if (!r.ok) return msg("installMsg", r.data.error || "HTTP " + r.status, false);
  msg("installMsg", `已写入 ${r.data.path}。在 Cursor 的 MCP 设置里把 marriott-mcp 关掉再打开即可生效`, true);
  step(5);
}

// ---------------------------------------------------------------- MCP client (Streamable HTTP, JSON mode)
let rpcId = 0;
async function rpc(method, params, proto) {
  const headers = { "Content-Type": "application/json", Accept: "application/json, text/event-stream",
                    Authorization: "Bearer " + state.token };
  if (proto) headers["MCP-Protocol-Version"] = proto;
  const notify = method.startsWith("notifications/");
  const body = { jsonrpc: "2.0", method, params: params || {} };
  if (!notify) body.id = ++rpcId;
  const r = await fetch(state.mcpUrl, { method: "POST", headers, body: JSON.stringify(body) });
  if (r.status === 401) throw new Error("HTTP 401：token 无效或已吊销");
  if (notify) return null;
  if (!r.ok) throw new Error("HTTP " + r.status + " " + (await r.text()).slice(0, 200));
  const d = await r.json();
  if (d.error) throw new Error(d.error.message || JSON.stringify(d.error));
  return d.result;
}

function toolValue(result) {
  if (result.isError) throw new Error((result.content || []).map((c) => c.text).join(" "));
  const s = result.structuredContent;
  if (s !== undefined && s !== null) return s.result !== undefined && Object.keys(s).length === 1 ? s.result : s;
  const t = (result.content || []).map((c) => c.text).join("");
  try { return JSON.parse(t); } catch { return t; }
}

function addRow(name, ok, detail) {
  const tb = $("testTable").querySelector("tbody");
  const res = el("td", { text: ok ? "✓ 成功" : "✗ 失败" });
  res.style.color = ok ? "var(--ok)" : "var(--bad)";
  tb.append(el("tr", {}, el("td", { text: name }), res, el("td", { text: detail })));
}

async function onTest() {
  if (!state.token) return;
  $("testTable").classList.remove("hidden");
  $("testTable").querySelector("tbody").replaceChildren();
  $("btnTest").disabled = true;
  msg("testMsg", "运行中…");
  let failed = 0;
  const run = async (name, fn) => {
    try { addRow(name, true, await fn()); return true; }
    catch (e) { failed++; addRow(name, false, e.message); return false; }
  };
  try {
    // Negative control: the gateway must refuse a request without a token.
    await run("无 token 应被拒绝", async () => {
      const r = await fetch(state.mcpUrl, { method: "POST", headers: { "Content-Type": "application/json",
        Accept: "application/json, text/event-stream" }, body: JSON.stringify({ jsonrpc: "2.0", id: 0, method: "ping" }) });
      if (r.status !== 401) throw new Error("期望 401，实际 " + r.status);
      return "HTTP 401（符合预期）";
    });
    let proto = null;
    const okInit = await run("initialize", async () => {
      const res = await rpc("initialize", { protocolVersion: "2025-06-18", capabilities: {},
        clientInfo: { name: "marriott-portal", version: "1.0" } });
      proto = res.protocolVersion;
      await rpc("notifications/initialized", {}, proto);
      return `${res.serverInfo.name} ${res.serverInfo.version} · protocol ${proto}`;
    });
    if (okInit) {
      await run("tools/list", async () => {
        const res = await rpc("tools/list", {}, proto);
        return res.tools.length + " 个工具：" + res.tools.map((t) => t.name).join(", ");
      });
      await run("whoami", async () => {
        const v = toolValue(await rpc("tools/call", { name: "whoami", arguments: {} }, proto));
        return `${v.sub} <${v.email}> · token 携带：${(v.bound || []).join(", ")}`;
      });
      await run("check_connections", async () => {
        const v = toolValue(await rpc("tools/call", { name: "check_connections", arguments: {} }, proto));
        const parts = Object.entries(v).map(([k, x]) => `${k}: ${x.ok ? "✓ " + describe(x.as) : "✗ " + x.error}`);
        if (Object.values(v).some((x) => !x.ok)) throw new Error(parts.join("  |  "));
        return parts.join("  |  ");
      });
    }
    msg("testMsg", failed ? `${failed} 项失败` : "全部通过：MCP 认证成功，网关已用你的凭证访问各系统", !failed);
    if (!failed) { step(6); }
  } finally { $("btnTest").disabled = false; }
}

async function onRevoke() {
  if (!state.token || !confirm("吊销后，你此前签发的所有 token 都会失效（包括已写入 Cursor 的）。继续？")) return;
  const r = await api("portal/api/revoke", {}, state.token);
  if (!r.ok) return msg("testMsg", r.data.error || "HTTP " + r.status, false);
  msg("testMsg", `已吊销（bind_ver=${r.data.bind_ver}）。再点「运行验证」可看到 401`, true);
}

async function init() {
  renderTools();
  try {
    const c = await (await fetch("portal/api/config")).json();
    state.mcpUrl = new URL(c.mcp_url).pathname;  // same origin as this page
    $("mcpPath").textContent = c.cursor_mcp_json;
  } catch { /* defaults */ }
  for (const id of ["sub", "email"]) $(id).addEventListener("input", () => step(2));
  $("btnVerify").onclick = onVerify;
  $("btnIssue").onclick = onIssue;
  $("btnCopyToken").onclick = () => copy(state.token, "issueMsg");
  $("btnCopyCfg").onclick = () => copy(JSON.stringify(state.cfg, null, 2), "installMsg");
  $("btnInstall").onclick = onInstall;
  $("btnTest").onclick = onTest;
  $("btnRevoke").onclick = onRevoke;
}
init();
