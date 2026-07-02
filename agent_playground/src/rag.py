from pathlib import Path
from typing import List

from langchain_core.documents import Document
from langchain_core.retrievers import BaseRetriever
from langchain_core.tools import tool


class KeywordRetriever(BaseRetriever):
    documents: List[Document]
    k: int = 4

    def _get_relevant_documents(self, query: str, *, run_manager=None) -> List[Document]:
        query_terms = {term.lower() for term in query.replace("？", " ").replace("，", " ").split() if term}
        scored = []

        for document in self.documents:
            content = document.page_content.lower()
            score = sum(1 for term in query_terms if term in content)
            if score:
                scored.append((score, document))

        if not scored:
            return self.documents[: self.k]

        scored.sort(key=lambda item: item[0], reverse=True)
        return [document for _, document in scored[: self.k]]


def load_documents() -> List[Document]:
    root = Path(__file__).resolve().parents[1]
    knowledge_file = root / "data" / "knowledge_base.md"
    text = knowledge_file.read_text(encoding="utf-8")

    chunks = [chunk.strip() for chunk in text.split("\n## ") if chunk.strip()]
    documents = []
    for index, chunk in enumerate(chunks, start=1):
        if not chunk.startswith("#"):
            chunk = "## " + chunk
        documents.append(Document(page_content=chunk, metadata={"source": str(knowledge_file), "chunk": index}))
    return documents


def build_rag_tool():
    retriever = KeywordRetriever(documents=load_documents())

    @tool("project_knowledge_search")
    def project_knowledge_search(query: str) -> str:
        """查询本地项目知识库，适合回答心理测试项目、接口、架构、扩展建议等问题。"""
        documents = retriever.invoke(query)
        return "\n\n".join(document.page_content for document in documents)

    return project_knowledge_search
