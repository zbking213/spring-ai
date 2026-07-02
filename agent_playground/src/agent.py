import os

from dotenv import load_dotenv
from langchain.agents import AgentExecutor, create_tool_calling_agent
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_openai import ChatOpenAI

from src.rag import build_rag_tool
from src.tools import calculator, current_time, mock_weather


def build_agent():
    load_dotenv()

    llm = ChatOpenAI(
        model=os.getenv("OPENAI_MODEL", "gpt-4o-mini"),
        base_url=os.getenv("OPENAI_BASE_URL", "https://api.openai.com/v1"),
        api_key=os.getenv("OPENAI_API_KEY"),
        temperature=0.4,
    )

    tools = [
        calculator,
        current_time,
        mock_weather,
        build_rag_tool(),
    ]

    prompt = ChatPromptTemplate.from_messages(
        [
            (
                "system",
                "你是一个会使用工具和本地知识库的中文 Agent。"
                "遇到计算、时间、天气、项目资料查询时，优先调用工具。"
                "回答要简洁、可靠。如果资料不足，直接说明不确定。",
            ),
            ("human", "{input}"),
            MessagesPlaceholder("agent_scratchpad"),
        ]
    )

    agent = create_tool_calling_agent(llm, tools, prompt)
    return AgentExecutor(agent=agent, tools=tools, verbose=True)
