from datetime import datetime

from langchain_core.tools import tool


@tool
def calculator(expression: str) -> str:
    """计算数学表达式，只接受数字和基础运算符。示例：24 * 18。"""
    allowed = set("0123456789+-*/(). %")
    if any(char not in allowed for char in expression):
        return "表达式包含不允许的字符。"

    try:
        result = eval(expression, {"__builtins__": {}}, {})
        return str(result)
    except Exception as exc:
        return "计算失败：" + str(exc)


@tool
def current_time() -> str:
    """获取当前本地时间。"""
    return datetime.now().strftime("%Y-%m-%d %H:%M:%S")


@tool
def mock_weather(city: str) -> str:
    """查询城市天气。当前是示例工具，返回模拟天气。"""
    return city + " 今天多云，适合写代码和测试 Agent。"
