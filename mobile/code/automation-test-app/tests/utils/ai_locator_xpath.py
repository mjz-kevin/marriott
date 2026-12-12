# ai_locator.py
import requests
from appium.webdriver.common.appiumby import AppiumBy


class AILocatorXPATH:
    def __init__(self, model="phi3:mini", base_url="http://localhost:11434"):
        self.model = model
        self.base_url = base_url

    def build_xpath_prompt(self, description: str, xml: str) -> tuple[str, str]:
        system_prompt = (
            "你是一个专业的 Android UI 自动化测试工具，只做一件事：根据 XML 和描述生成 XPath。\n"
            "你必须遵守以下规则：\n"
            "1. 用户看到的文字（如“登录”、“查找酒店”）通常在 android.widget.TextView 的 text 属性中。\n"
            "2. 但可点击的“按钮”通常是其父级容器（如 android.view.View 或 ViewGroup），且 clickable='true'。\n"
            "3. 绝对不要选择 clickable='false' 的元素，即使它叫 Button。\n"
            "4. 优先使用 resource-id 定位。如果 resource-id 存在，直接返回 //*[@resource-id='xxx']。\n"
            "5. 如果没有 resource-id，再通过子元素的 text 定位，例如：//*[.//TextView[@text='目标文字']]。\n"
            "6. 不要编造 XML 中不存在的节点或路径。\n"
            "7. 你的输出必须仅为一行以 '//' 开头的 XPath 表达式，不要任何解释、标点、空格或 markdown。\n"
            "8. 如果完全找不到，返回 //*[1]。\n"
            "现在开始任务："
        )

        user_prompt = f"描述的元素: {description}\n\nXML:\n{xml}\n\nXPath:"

        return system_prompt, user_prompt

    def _get_llm_response(self, description, xml):
        system_prompt, user_prompt = self.build_xpath_prompt(description, xml)

        response = requests.post(
            f"{self.base_url}/api/chat",
            json={
                "model": self.model,
                "messages": [
                    {"role": "system", "content": system_prompt},
                    {"role": "user", "content": user_prompt},
                ],
                "stream": False,
                "options": {
                    "temperature": 0.0,
                    "top_p": 10,
                    "repeat_penalty": 1.0,
                    "num_predict": 80,
                },
            },
            timeout=120,
        )
        response.raise_for_status()
        data = response.json()
        if "error" in data:
            raise Exception(f"LLM error: {data['error']}")
        return data["message"]["content"].strip()

    def find_xpath_by_description(self, driver, description, max_xml_length=50000):
        """通过自然语言描述生成 XPath"""
        # 获取页面 XML（截断避免 token 超限）
        # xml = driver.page_source
        xml = "<android.view.View index='2' package='com.marriott.mrt_tst_cn' class='android.view.View' text='' checkable='false' checked='false' clickable='false' enabled='true' focusable='false' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[144,1372][1136,1679]' displayed='true' a11y-important='false' screen-reader-focusable='false' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false'>\r\n                              <android.widget.TextView index='0' package='com.marriott.mrt_tst_cn' class='android.widget.TextView' text='上海' resource-id='location' checkable='false' checked='false' clickable='true' enabled='true' focusable='true' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[144,1379][514,1523]' displayed='true' a11y-important='true' screen-reader-focusable='true' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                              <android.view.View index='1' package='com.marriott.mrt_tst_cn' class='android.view.View' text='' checkable='false' checked='false' clickable='true' enabled='true' focusable='true' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[613,1379][1136,1523]' displayed='true' a11y-important='true' screen-reader-focusable='true' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false'>\r\n                                <android.widget.TextView index='0' package='com.marriott.mrt_tst_cn' class='android.widget.TextView' text='2月13日' resource-id='startDate' checkable='false' checked='false' clickable='false' enabled='true' focusable='false' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[613,1420][766,1481]' displayed='true' a11y-important='true' screen-reader-focusable='false' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                                <android.view.View index='1' package='com.marriott.mrt_tst_cn' class='android.view.View' text='' resource-id='arrowIcon' checkable='false' checked='false' clickable='false' enabled='true' focusable='false' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[851,1427][899,1475]' displayed='true' a11y-important='false' screen-reader-focusable='false' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                                <android.widget.TextView index='2' package='com.marriott.mrt_tst_cn' class='android.widget.TextView' text='2月14日' resource-id='endDate' checkable='false' checked='false' clickable='false' enabled='true' focusable='false' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[983,1420][1136,1481]' displayed='true' a11y-important='true' screen-reader-focusable='false' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                              </android.view.View>\r\n                              <android.view.View index='2' package='com.marriott.mrt_tst_cn' class='android.view.View' text='' resource-id='tooltipExpandCollapseButton' checkable='false' checked='false' clickable='true' enabled='true' focusable='true' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[132,1547][276,1691]' displayed='true' a11y-important='true' screen-reader-focusable='true' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                              <android.view.View index='3' package='com.marriott.mrt_tst_cn' class='android.view.View' text='' resource-id='findHotelButton' checkable='false' checked='false' clickable='true' enabled='true' focusable='true' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[312,1547][1136,1691]' displayed='true' a11y-important='true' screen-reader-focusable='true' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false'>\r\n                                <android.widget.TextView index='0' package='com.marriott.mrt_tst_cn' class='android.widget.TextView' text='查找酒店' checkable='false' checked='false' clickable='false' enabled='true' focusable='false' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[646,1591][802,1647]' displayed='true' a11y-important='true' screen-reader-focusable='false' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                                <android.widget.Button index='1' package='com.marriott.mrt_tst_cn' class='android.widget.Button' text='' checkable='false' checked='false' clickable='false' enabled='true' focusable='false' focused='false' long-clickable='false' password='false' scrollable='false' selected='false' bounds='[312,1559][1136,1679]' displayed='true' a11y-important='true' screen-reader-focusable='false' drawing-order='0' showing-hint='false' text-entry-key='false' dismissable='false' a11y-focused='false' heading='false' live-region='0' context-clickable='false' content-invalid='false' />\r\n                             </android.view.View>\r\n                            </android.view.View>\r\n          "

        # replace double quotes to single quotes to avoid breaking the prompt format
        xml = xml.replace('"', "'")
        xml = xml.replace("\n", "")
        xml = xml.replace("\r", "")
        if len(xml) > max_xml_length:
            xml = xml[:max_xml_length] + "...(truncated)"

        # 调用 LLM
        raw_output = self._get_llm_response(description, xml)

        # 清理输出
        xpath = self.clean_xpath_output(raw_output)

        return xpath

    def clean_xpath_output(self, raw_output: str) -> str | None:
        """
        清洗 LLM 输出，提取合法 XPath 或 None。
        """
        if not raw_output:
            return None

        # 阶段1: 去除 Markdown 代码块（支持多行）
        output = raw_output.strip()
        if output.startswith("```") and output.endswith("```"):
            # 提取代码块内容（去掉首尾行）
            lines = output.splitlines()
            if len(lines) >= 3:
                output = "\n".join(lines[1:-1]).strip()
            else:
                output = lines[0][3:-3].strip() if len(lines) == 1 else ""

        # 阶段2: 只保留第一行（防止模型啰嗦）
        first_line = output.split("\n")[0].strip()

        # 阶段3: 移除可能的引号（单/双）
        candidate = first_line
        if (candidate.startswith('"') and candidate.endswith('"')) or (
            candidate.startswith("'") and candidate.endswith("'")
        ):
            candidate = candidate[1:-1].strip()

        # 阶段4: 统一 null 判断（不区分大小写）
        if candidate.lower() in {"null", "none", "not found", ""}:
            return None

        # 阶段5: 基本合法性检查
        candidate = candidate.strip()
        if not candidate.startswith("//"):
            return None  # 不是有效 XPath

        if len(candidate) > 100:
            return None  # 违反长度限制

        # 阶段6: 简单字符合法性（避免注入或乱码）
        if not all(c.isprintable() and c not in "\t\r" for c in candidate):
            return None

        return candidate

    def find_element(self, driver, description):
        """主入口：返回可操作的 Appium 元素"""
        xpath = self.find_xpath_by_description(driver, description)
        try:
            return driver.find_element(AppiumBy.XPATH, xpath)
        except Exception as e:
            raise Exception(f"AI generated invalid XPath: {xpath}. Error: {str(e)}")



# 以下代码用于本地调试，避免在模块导入时执行
if __name__ == "__main__":
    description = "名字是‘查找酒店’的按钮"
    aILocatorXPATH = AILocatorXPATH()
    # 这里需要传入一个有效的 driver 实例
    # 示例仅用于手工运行时测试，生产环境请删除或替换
    # aILocatorXPATH.find_element(driver, description)
