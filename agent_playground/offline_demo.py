from src.rag import KeywordRetriever, load_documents
from src.tools import calculator, current_time, mock_weather
import re


def answer(question: str) -> str:
    if any(word in question for word in ["计算", "等于", "*", "+", "-", "/"]):
        matches = re.findall(r"[0-9+\-*/(). %]+", question)
        expression = "".join(matches).strip()
        return "工具 calculator 返回：" + calculator.invoke({"expression": expression})

    if "时间" in question or "几点" in question:
        return "工具 current_time 返回：" + current_time.invoke({})

    if "天气" in question:
        city = question.replace("天气", "").replace("怎么样", "").replace("？", "").strip() or "本地"
        return "工具 mock_weather 返回：" + mock_weather.invoke({"city": city})

    retriever = KeywordRetriever(documents=load_documents())
    docs = retriever.invoke(question)
    context = "\n\n".join(doc.page_content for doc in docs[:2])
    return "RAG 检索到这些资料：\n\n" + context


def main():
    print("离线 Agent Demo 已启动。输入 exit 退出。")
    while True:
        question = input("\n你：").strip()
        if question.lower() in {"exit", "quit", "q"}:
            break
        if question:
            print("\nAgent：")
            print(answer(question))


if __name__ == "__main__":
    main()
