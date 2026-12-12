# XPath 语法全景速查与实用指南

## 1. 核心基础语法

| 表达式 | 作用说明 | 示例 | 示例说明 |
| :--- | :--- | :--- | :--- |
| `nodename` | 选取此节点的所有子节点 | `div` | 选取所有 `<div>` 节点 |
| `/` | 从根节点选取，或表示直接子节点（绝对路径） | `/html/body/div` | 从根节点严格按层级选取直接子 `<div>` |
| `//` | 从任意位置选取匹配的节点（相对路径） | `//input` | 选取文档中所有的 `<input>` 元素 |
| `.` | 选取当前节点 | `./span` | 选取当前节点下的直接子元素 `<span>` |
| `..` | 选取当前节点的父节点 | `../div` | 选取当前节点父级下的 `<div>` |
| `@` | 选取属性 | `//@id` | 选取所有具有 `id` 属性的节点 / 提取属性 |
| `*` | 通配符，匹配任意元素节点 | `//*[@class='btn']` | 选取拥有 `class='btn'` 的任意元素 |
| `@*` | 通配符，匹配任意属性节点 | `//input[@*]` | 选取所有带有任意属性的 `<input>` |
| `node()` | 匹配任意类型的节点（元素、文本、注释等） | `//div/node()` | 选取 `<div>` 下的所有子节点 |

---

## 2. 谓语与条件筛选（Predicates）

谓语嵌套在方括号 `[...]` 中，用于定位特定节点。**注意：XPath 索引从 `1` 开始**。

### 2.1 索引与位置筛选
- `//li[1]`：选取各父节点下的第 1 个 `<li>` 元素
- `(//li)[1]`：选取全局匹配结果中的第 1 个 `<li>` 元素
- `//li[last()]`：选取最后一个 `<li>`
- `//li[last()-1]`：选取倒数第 2 个 `<li>`
- `//li[position() < 3]`：选取前 2 个 `<li>`
- `//li[position() mod 2 = 1]`：选取奇数位的 `<li>`

### 2.2 属性与文本匹配
- `//input[@id]`：选取包含 `id` 属性的 `<input>`
- `//input[@id='username']`：选取 `id` 精确等于 `username` 的 `<input>`
- `//button[text()='提交']`：选取文本内容精确为 `提交` 的 `<button>`
- `//a[@target='_blank']`：选取 `target` 属性为 `_blank` 的 `<a>`

---

## 3. 逻辑运算与多路径

| 运算符 | 含义 | 示例 |
| :--- | :--- | :--- |
| `and` | 与（多条件同时满足） | `//input[@type='text' and @name='user']` |
| `or` | 或（满足任一条件） | `//button[@id='submit' or @name='btn-submit']` |
| `not()` | 非（否定条件） | `//input[not(@type='hidden')]` |
| `\|` | 结果集合并（并集） | `//h1 \| //h2 \| //h3` |
| `=`, `!=` | 等于、不等于 | `//div[@role!='dialog']` |
| `<`, `<=`, `>`, `>=` | 数值大小比较 | `//span[@data-price > 100]` |

---

## 4. 常用内置函数

| 函数 | 示例 | 说明 |
| :--- | :--- | :--- |
| `contains()` | `//div[contains(@class, 'active')]` | 属性或文本包含指定子串（处理多 class 最常用） |
| `contains(text(), ...)` | `//button[contains(text(), '确定')]` | 元素直接文本包含指定内容 |
| `contains(., ...)` | `//div[contains(., '余额')]` | 包含当前节点及所有子孙节点的文本 |
| `starts-with()` | `//input[starts-with(@id, 'user_')]` | 属性值或文本以指定前缀开头 |
| `normalize-space()` | `//span[normalize-space(text())='保存']` | 去除首尾空格并将连续空白字符压缩为单个空格 |
| `string-length()` | `//input[string-length(@value) > 10]` | 字符串长度判断 |
| `concat()` | `//a[@href=concat('/user/', @id)]` | 字符串拼接 |

---

## 5. XPath 轴（Axes）体系

轴用于处理**父子回溯、兄弟节点、祖先关联**等相对层级定位。

```
        ancestor (祖先节点)
               │
          parent (父节点)
               │
preceding-sibling ── [self] ── following-sibling
 (前面的同级兄弟)      (当前)     (后面的同级兄弟)
               │
          child (子节点)
               │
       descendant (后代节点)
```

| 轴名称 | 作用 | 经典示例 |
| :--- | :--- | :--- |
| `parent::` | 选取父节点 | `//span[@id='item']/parent::div` （等价于 `//span[@id='item']/..`） |
| `ancestor::` | 选取所有先辈节点（父、祖父等） | `//input[@id='agree']/ancestor::form` |
| `following-sibling::` | 选取当前节点**之后**的同级兄弟节点 | `//label[text()='用户名']/following-sibling::input[1]` |
| `preceding-sibling::` | 选取当前节点**之前**的同级兄弟节点 | `//input[@id='email']/preceding-sibling::label[1]` |
| `descendant::` | 选取当前节点的所有后代节点 | `//form[@id='login']/descendant::input` （等价于 `//form[@id='login']//input`） |
| `following::` | 选取当前节点结束标签之后的所有节点 | `//input[@id='start']/following::input[1]` |
| `preceding::` | 选取当前节点开始标签之前的所有节点 | `//button[@id='save']/preceding::input[1]` |

---

## 6. UI 自动化与抓取高频实战场景

### 6.1 复合 Class 匹配
```xpath
// 基础模糊匹配
//button[contains(@class, 'btn-primary')]

// 严谨匹配（避免匹配到 btn-primary-lg）
//button[contains(concat(' ', normalize-space(@class), ' '), ' btn-primary ')]
```

### 6.2 基于相邻标签文本定位输入框
```xpath
// 1. 同级兄弟节点定位
//label[contains(text(), '手机号')]/following-sibling::input[1]

// 2. 表单容器回溯定位
//span[text()='密码']/ancestor::div[contains(@class,'form-item')]//input
```

### 6.3 表格按行内容定位操作按钮
```xpath
// 找到包含特定文本的行，再定位该行内部的操作按钮
//table//tr[td[text()='James.Zhang3']]//button[text()='编辑']
```

### 6.4 移动端 UI 自动化定位 (Appium / Airtest / UI Automator)
- **Android**:
  ```xpath
  //android.widget.TextView[@text='搜索房型' and @resource-id='com.example.app:id/tv_search']
  ```
- **iOS**:
  ```xpath
  //XCUIElementTypeButton[@name='Booking' and @visible='true']
  ```

---

## 7. 编写与优化最佳实践

1. **避免脆弱的绝对路径**：切勿使用 `/html/body/div[2]/div[1]/ul/li[3]`，页面结构微调极易失效。
2. **收敛检索范围提升性能**：
   - 优先指定明确标签名（如 `//input` 优于 `//*`）。
   - 限定容器范围（如 `//form[@id='login']//input` 优于全局检索）。
3. **善用文本修剪**：处理带换行、多空格或动态空格的文本时，优先使用 `normalize-space()`。
4. **优先选择稳定属性**：优先使用 `id`、`data-testid`、`name`、`resource-id` 等业务唯一标识。
