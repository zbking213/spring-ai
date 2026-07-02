from src.agent import build_agent


def main():
    agent = build_agent()
    print("Agent Playground 已启动。输入 exit 退出。")
    print("可以试试：这个心理测试项目有哪些接口？")

    while True:
        question = input("\n你：").strip()
        if question.lower() in {"exit", "quit", "q"}:
            print("Agent：下次继续玩。")
            break
        if not question:
            continue

        try:
            result = agent.invoke({"input": question})
            print("\nAgent：")
            print(result["output"])
        except Exception as exc:
            print("\nAgent：运行失败了，先检查 .env 里的模型配置。")
            print(str(exc))


if __name__ == "__main__":
    main()
