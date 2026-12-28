"""Builds the vector store. Run it once: python ingestion.py

Use retriever.py (not this file) to read from the store.
"""

from dotenv import load_dotenv
from langchain_chroma import Chroma
from langchain_text_splitters import RecursiveCharacterTextSplitter
from langchain_unstructured import UnstructuredLoader

from retriever import COLLECTION_NAME, PERSIST_DIRECTORY, embeddings

load_dotenv()

urls = [
    "https://lilianweng.github.io/posts/2023-06-23-agent/",
    "https://lilianweng.github.io/posts/2023-03-15-prompt-engineering/",
    "https://lilianweng.github.io/posts/2023-10-25-adv-attack-llm/",
]


def ingest() -> int:
    """Load the pages, split them and store them. Returns the number of chunks."""
    docs = [
        UnstructuredLoader(
            web_url=url, chunking_strategy="basic", max_characters=1000000
        ).load()
        for url in urls
    ]
    docs_list = [item for sublist in docs for item in sublist]

    text_splitter = RecursiveCharacterTextSplitter.from_tiktoken_encoder(
        chunk_size=250, chunk_overlap=0
    )
    doc_splits = text_splitter.split_documents(docs_list)

    # Start from an empty collection so reruns don't store every chunk twice
    Chroma(
        collection_name=COLLECTION_NAME,
        persist_directory=PERSIST_DIRECTORY,
        embedding_function=embeddings,
    ).delete_collection()

    Chroma.from_documents(
        documents=doc_splits,
        collection_name=COLLECTION_NAME,
        embedding=embeddings,
        persist_directory=PERSIST_DIRECTORY,
    )
    return len(doc_splits)


if __name__ == "__main__":
    print("Ingesting...")
    count = ingest()
    print(f"Stored {count} chunks in '{COLLECTION_NAME}'")
