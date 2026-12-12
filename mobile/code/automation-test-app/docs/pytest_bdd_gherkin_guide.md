# pytest-bdd 中 Gherkin 语法与实战全景指南

本文档全面梳理了在 Python 测试框架 **pytest-bdd** 中使用 **Gherkin** 规范编写行为驱动开发（BDD）测试用例的语法规则、底层机制、代码绑定方式及最佳实践。

---

## 1. Gherkin 核心关键字体系

Gherkin 是一种使用自然语言描述软件行为的结构化语言。pytest-bdd 原生支持英文及本地化中文关键字。

| 关键字 (English) | 中文关键字 | 核心作用说明 | pytest-bdd 对应装饰器 |
| :--- | :--- | :--- | :--- |
| **`Feature:`** | `功能:` | 特性根节点，描述功能模块、背景及业务目标 | `scenarios()` / `scenario()` |
| **`Background:`** | `背景:` | 特性内**每个场景执行前**均会运行的公共前置步骤 | `@given` / `@when` |
| **`Scenario:`** | `场景:` | 具体的独立测试用例/业务行为路径 | 由测试用例函数关联 |
| **`Scenario Outline:`** | `场景大纲:` / `场景模板:` | 参数化数据驱动场景，配合 `Examples:` 批量执行 | 由测试用例函数关联 |
| **`Examples:`** | `例子:` / `示例:` | `Scenario Outline` 对应的数据集表格 | 自动注入为步骤参数 |
| **`Given`** | `假如:` / `假设:` | 描述系统的**初始状态或前置条件** | `@given` |
| **`When`** | `当:` | 描述用户的**关键操作或触发动作** | `@when` |
| **`Then`** | `那么:` | 描述操作后的**预期结果与断言** | `@then` |
| **`And`** | `而且:` / `并且:` | 顺承连接词，延续上一个步骤的逻辑类型 | 继承前序步骤类型 (`@given`/`@when`/`@then`) |
| **`But`** | `但是:` | 转折连接词，用于否定/排除，延续上一个步骤的逻辑类型 | 继承前序步骤类型 (`@given`/`@when`/`@then`) |
| **`@tag`** | 标签 | 场景或特性标记，直接映射为 `pytest.mark` | `@pytest.mark.<tag>` |

---

## 2. 深入剖析：`And` 与 `But` 的底层机制与区别

### 2.1 底层执行机制
在 Gherkin 和 pytest-bdd 中：
- **`And` 和 `But` 本质完全一样**：它们本身不是独立的步骤类型，不具有独立的执行语义。
- **类型继承**：它们严格**继承紧随其前面的那个主步骤（Given / When / Then）的类型**。
- **没有独立装饰器**：pytest-bdd 中**没有** `@and` 或 `@but` 装饰器。

```
Given 前置条件 A
And 前置条件 B        ──> 底层均作为 Given 执行，Python 代码中使用 @given 绑定
But 特殊状态限制 C    ──> 底层亦作为 Given 执行，Python 代码中使用 @given 绑定

When 触发动作 A
And 触发动作 B        ──> 底层均作为 When 执行，Python 代码中使用 @when 绑定

Then 验证断言 A
And 验证断言 B        ──> 底层均作为 Then 执行，Python 代码中使用 @then 绑定
But 排除断言 C        ──> 底层亦作为 Then 执行，Python 代码中使用 @then 绑定
```

### 2.2 为什么还要区分 `And` 与 `But`？
两者唯一的差异在于 **自然语言可读性（修辞与业务表达）**：
- **`And`（加法/顺承）**：用于正向补充、并行状态（“做这件事，**并且**也做那件事” / “期望 A 发生，**并且** B 也发生”）。
- **`But`（减法/转折）**：用于转折、否定、边界排除（“期望 A 发生，**但是**不应出现 B” / “前置满足 A，**但**未完成 B”）。

> **设计哲学**：*执行交给逻辑（Given/When/Then），表述交给修辞（And/But）。*

### 2.3 `But` 典型使用场景与代码示例

#### 场景一：在 `Then` 后做「否定断言 / 排除检查」（最常用 ⭐）
```gherkin
Scenario: 过滤无库存房型
  Given 用户进入酒店详情页
  When 用户筛选 "立即确认" 房型
  Then 页面应展示可预订的房型列表
  But 页面不应出现任何 "满房" 标签的房型
```
```python
from pytest_bdd import given, when, then, parsers

@then("页面应展示可预订的房型列表")
def check_available_rooms(room_page):
    assert len(room_page.get_available_rooms()) > 0

# 虽在 feature 中写作 But，但在 Python 步骤定义中必须使用 @then
@then(parsers.parse('页面不应出现任何 "{status}" 标签的房型'))
def check_no_status_tag(room_page, status):
    tags = room_page.get_all_room_status_tags()
    assert status not in tags
```

#### 场景二：在 `Given` 后表示「前置条件的排除或特殊状态」
```gherkin
Scenario: 未实名认证用户尝试积分兑换
  Given 用户已成功登录会员账户
  But 用户账户尚未完成实名认证
  When 用户点击 "积分兑换"
  Then 系统应提示 "请先完成实名认证"
```
```python
from pytest_bdd import given, when, then

@given("用户已成功登录会员账户")
def user_logged_in(auth_service):
    auth_service.login(user="test_member")

# 紧跟在 Given 后面，代码中使用 @given
@given("用户账户尚未完成实名认证")
def user_not_verified(auth_service):
    auth_service.set_verified_status(False)
```

---

## 3. 进阶语法模式与数据驱动

### 3.1 场景大纲与数据驱动 (Scenario Outline & Examples)
```gherkin
Feature: 优惠券核销计算

  Scenario Outline: 满减券抵扣金额校验
    Given 用户购物车金额为 <order_amount> 元
    When 用户选择使用了满 <threshold> 减 <discount> 的优惠券
    Then 最终应付金额应为 <final_amount> 元

    Examples:
      | order_amount | threshold | discount | final_amount |
      | 500          | 300       | 50       | 450          |
      | 1000         | 800       | 150      | 850          |
```

### 3.2 多行文本 (DocString) 与数据表格 (Data Tables)
```gherkin
Feature: 接口 Mock 与数据对比

  Scenario: 发送 Mock 响应报文与房型列表核对
    When 接收到支付回调报文:
      """json
      {
        "transaction_id": "TX_20260921_001",
        "status": "SUCCESS"
      }
      """
    Then 房型列表应包含以下项:
      | room_type   | max_guests |
      | 豪华大床房   | 2          |
      | 行政双床房   | 2          |
```

---

## 4. pytest-bdd 关键机制与步骤解析器 (Parsers)

pytest-bdd 提供了 3 种主要的文本参数解析器：

1. **`parsers.parse`（基础字符串模板，最常用）**
   - 支持格式化类型转换，如 `{count:d}` (整数)、`{price:f}` (浮点数)、`{name}` (字符串)。
2. **`parsers.re`（正则表达式解析器）**
   - 使用命名分组提取复杂格式：`(?P<city>\w+)`。
3. **`parsers.cfparse`（复合格式解析器）**
   - 结合了 parse 语法与正则验证能力。

```python
import json
from pytest_bdd import scenarios, given, when, then, parsers

# 批量加载指定 feature 文件中的所有场景
scenarios('features/booking.feature')

@given(parsers.parse('用户购物车金额为 {order_amount:d} 元'), target_fixture="cart")
def init_cart(order_amount):
    return {"amount": order_amount}

@when(parsers.parse('用户选择使用了满 {threshold:d} 减 {discount:d} 的优惠券'))
def apply_coupon(cart, threshold, discount):
    if cart["amount"] >= threshold:
        cart["final_amount"] = cart["amount"] - discount
    else:
        cart["final_amount"] = cart["amount"]

@then(parsers.parse('最终应付金额应为 {final_amount:d} 元'))
def verify_final_amount(cart, final_amount):
    assert cart["final_amount"] == final_amount
```

---

## 5. 步骤间数据共享与 Fixture 机制

pytest-bdd 深度利用 pytest 的 **Fixture** 体系实现步骤间的数据传递：

1. **`target_fixture` 机制**：在 `@given` 或 `@when` 中声明 `target_fixture="xxx"`，步骤函数的返回值会自动注册为同名 fixture，后续步骤只需在函数入参中声明即可引用。
2. **上下文对象字典**：也可以在 `conftest.py` 中定义一个公共的 `context` fixture（字典或对象），在各个步骤中注入并读写属性。

```python
@given("创建待测试订单", target_fixture="current_order")
def create_order():
    return {"order_id": "ORD_12345", "status": "PENDING"}

@when("用户完成支付")
def pay_order(current_order):
    current_order["status"] = "PAID"

@then("订单状态应更新为已支付")
def check_order_status(current_order):
    assert current_order["status"] == "PAID"
```

---

## 6. Gherkin 编写最佳实践与反模式清单

### 6.1 黄金法则
1. **声明式（Declarative）优于命令式（Imperative）**：
   - ❌ *反模式*：`When 用户在 id="kw" 输入框输入 "万豪" And 用户点击 id="su" 按钮`
   - ✅ *最佳实践*：`When 用户搜索 "万豪"`
2. **业务语义聚焦**：Gherkin 是跨职能团队（PM、QA、Dev）的沟通媒介，应描述**业务目标与行为**，而非实现细节。
3. **Given / When / Then 各司其职**：
   - `Given` 仅准备环境状态，不触发核心业务流程。
   - `When` 聚焦于触发动作（通常 1~2 个关键动作）。
   - `Then` 专注于断言验证，不产生业务副作用。
4. **用例独立性**：每个 `Scenario` 必须独立可执行且支持并行重跑，严禁依赖其他用例执行后的残留状态。
