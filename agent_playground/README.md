# Agent Playground

一个最小但完整的 LangChain Agent 练手项目，包含：

- Agent：会根据问题决定直接回答、调用工具、或走知识库检索
- Function Calling：天气、计算器、时间等工具示例
- RAG：从本地 Markdown 知识库检索内容，再交给大模型回答

## 目录

```text
agent_playground/
  app.py                 # 命令行入口
  requirements.txt       # 依赖
  .env.example           # 环境变量示例
  data/
    knowledge_base.md    # RAG 本地知识库
  src/
    agent.py             # Agent 组装
    rag.py               # 检索器
    tools.py             # Function calling 工具
```

## 安装

建议使用 Python 3.10 到 3.12。你当前电脑是 Python 3.13，部分 AI 依赖可能还没完全适配；如果安装失败，换 3.12 最稳。

```bash
cd agent_playground
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
```

## 配置

复制 `.env.example` 为 `.env`，填入你的 Key：

```bash
OPENAI_API_KEY=你的Key
OPENAI_MODEL=gpt-4o-mini
OPENAI_BASE_URL=https://api.openai.com/v1
```

如果你用的是兼容 OpenAI 的国内模型服务，也可以改 `OPENAI_BASE_URL` 和 `OPENAI_MODEL`。

## 运行

```bash
python app.py
```

可以试这些问题：

```text
今天 24 * 18 等于多少？
现在几点？
这个心理测试项目有哪些接口？
如果我要给心理测试加登录，你建议怎么做？
```

## 说明

这个 Demo 里 RAG 用的是本地关键词检索器，优点是轻量，不需要额外装向量数据库。之后你想升级，可以把 `src/rag.py` 换成 Chroma、FAISS、Milvus 或 pgvector。
