"""Read-only access to the vector store built by ingestion.py.

Importing this module is cheap: it only opens the existing Chroma collection.
Run `python ingestion.py` once first to create and fill it.
"""

from pathlib import Path

from dotenv import load_dotenv
from langchain_chroma import Chroma
from langchain_openai import OpenAIEmbeddings

load_dotenv()

COLLECTION_NAME = "rag-chroma"
PERSIST_DIRECTORY = str(Path(__file__).parent / ".chroma")

# The same model must be used for ingestion and for queries.
embeddings = OpenAIEmbeddings(model="text-embedding-3-small")

vectorstore = Chroma(
    collection_name=COLLECTION_NAME,
    persist_directory=PERSIST_DIRECTORY,
    embedding_function=embeddings,
)
retriever = vectorstore.as_retriever()
