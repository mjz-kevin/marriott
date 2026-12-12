"use strict";
// OAuth login page: verify PATs -> server mints a one-time code -> browser returns to the MCP client.

const TOOLS = {
  atlassian: { name: "Atlassian", sub: "Jira + Confluence", on: true,
    fields: [["email", "Atlassian 账号邮箱", "text"], ["api_token", "API Token", "password"]],
    link: ["https://id.atlassian.com/manage-profile/security/api-tokens", "创建 Atlassian API Token"] },
  harness: { name: "Harness", sub: "marriott.harness.io", on: true,
    fields: [["account_id", "Account ID", "text"], ["api_key", "API Key（pat.xxx）", "password"]],
    link: ["https://marriott.harness.io/ng/account", "Harness → 头像 → My API Keys"] },
  github: { name: "GitHub", sub: "git.marriott.com", on: false,
    fields: [["token", "Personal Access Token", "password"]],
    link: ["https://git.marriott.com/settings/tokens", "创建 GHES PAT"] },
  figma: { name: "Figma", sub: "figma.com", on: false,
    fields: [["token", "Personal Access Token", "password"]],
    link: ["https://www.figma.com/settings", "Figma → Settings → Personal access tokens"] },
};

const $ = (id) => document.getElementById(id);
const txn = new URLSearchParams(location.search).get("txn") || "";

function el(tag, attrs = {}, ...kids) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === "class") e.className = v; else if (k === "text") e.textContent = v; else e.setAttribute(k, v);
  }
  e.append(...kids);
  return e;
}

function msg(text, ok) { const m = $("msg"); m.textContent = text; m.className = "msg " + (ok === undefined ? "" : ok ? "ok" : "bad"); }
function setStatus(k, text, cls = "") { const s = $("st_" + k); s.textContent = text; s.className = "st " + cls; }

function renderTools() {
  for (const [key, t] of Object.entries(TOOLS)) {
    const cb = el("input", { type: "checkbox", id: "on_" + key });
    cb.checked = t.on;
    const card = el("div", { class: "tool" + (t.on ? "" : " off") });
    cb.addEventListener("change", () => { card.classList.toggle("off", !cb.checked); setStatus(key, ""); });
    const row = el("div", { class: "row" });
    for (const [f, label, type] of t.fields) {
      row.append(el("label", { text: label }, el("input", { type, id: `f_${key}_${f}`, autocomplete: "off", spellcheck: "false" })));
    }
    card.append(
      el("div", { class: "tool-head" }, cb, el("b", { text: t.name }), el("small", { text: t.sub }), el("span", { class: "st", id: "st_" + key })),
      el("div", { class: "fields" }, row, el("a", { href: t.link[0], target: "_blank", rel: "noopener noreferrer", text: "↗ " + t.link[1] })),
    );
    $("tools").append(card);
  }
  $("email").addEventListener("input", () => { const a = $("f_atlassian_email"); if (!a.dataset.touched) a.value = $("email").value; });
  $("f_atlassian_email").addEventListener("input", (e) => { e.target.dataset.touched = "1"; });
}

function collect() {
  const creds = {};
  for (const [key, t] of Object.entries(TOOLS)) {
    if ($("on_" + key).checked) creds[key] = Object.fromEntries(t.fields.map(([f]) => [f, $(`f_${key}_${f}`).value.trim()]));
  }
  return creds;
}

async function post(body) {
  const r = await fetch("login/submit", { method: "POST", headers: { "Content-Type": "application/json" },
                                                 body: JSON.stringify({ txn, ...body }) });
  let d = {}; try { d = await r.json(); } catch { /* empty */ }
  return { ok: r.ok, status: r.status, data: d };
}

function go(url) {
  $("form").classList.add("hidden");
  $("done").classList.remove("hidden");
  $("doneLink").href = url;
  window.location.href = url;
}

async function allow() {
  const creds = collect();
  if (!Object.keys(creds).length) return msg("至少勾选一个工具", false);
  for (const k of Object.keys(creds)) setStatus(k, "校验中…", "run");
  $("btnAllow").disabled = true; msg("校验中…");
  try {
    const r = await post({ sub: $("sub").value.trim(), email: $("email").value.trim(), creds });
    for (const [k, x] of Object.entries(r.data.results || {})) {
      setStatus(k, x.ok ? "✓ " + Object.values(x.as || {}).filter(Boolean).join(" · ") : "✗ " + x.error, x.ok ? "ok" : "bad");
    }
    if (!r.ok) return msg(r.data.error || "HTTP " + r.status, false);
    document.querySelectorAll("input[type=password]").forEach((i) => { i.value = ""; });
    msg("已授权：" + r.data.bound.join(", "), true);
    go(r.data.redirect);
  } catch (e) { msg("请求失败：" + e.message, false); }
  finally { $("btnAllow").disabled = false; }
}

async function deny() {
  const r = await post({ deny: true });
  if (r.ok) { $("doneText").textContent = "已取消授权，正在返回应用…"; go(r.data.redirect); }
  else msg(r.data.error || "HTTP " + r.status, false);
}

async function init() {
  renderTools();
  const r = await fetch("login/info?txn=" + encodeURIComponent(txn));
  const d = await r.json().catch(() => ({}));
  if (!r.ok) { $("clientName").textContent = "登录请求已失效"; msg(d.error || "请回到 Cursor 重新点击 Connect", false);
               $("btnAllow").disabled = $("btnDeny").disabled = true; return; }
  $("clientName").textContent = d.client_name;
  $("clientRedirect").textContent = "回调地址：" + d.redirect + "　·　资源：" + d.resource;
  $("btnAllow").onclick = allow;
  $("btnDeny").onclick = deny;
}
init();
