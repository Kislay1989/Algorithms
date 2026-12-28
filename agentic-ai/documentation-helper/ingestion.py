import asyncio
import os
import ssl
from typing import Any, Dict, List

import certifi
from dotenv import load_dotenv
from langchain_text_splitters import RecursiveCharacterTextSplitter
from langchain_chroma import Chroma
from langchain_core.documents import Document
from langchain_openai import OpenAIEmbeddings
from langchain_pinecone import PineconeVectorStore
from langchain_tavily import TavilyExtract, TavilyMap

from logger import Colors, log_error, log_header, log_info, log_success, log_warning

load_dotenv()

# Configure SSL context to use certifi certificates
ssl_context = ssl.create_default_context(cafile=certifi.where())
os.environ["SSL_CERT_FILE"] = certifi.where()
os.environ["REQUESTS_CA_BUNDLE"] = certifi.where()


embeddings = OpenAIEmbeddings(
    model="text-embedding-3-small",
    show_progress_bar=False,
    chunk_size=50,
    retry_min_seconds=10,
)
chroma = Chroma(persist_directory="chroma_db", embedding_function=embeddings)
vectorstore = PineconeVectorStore(
    index_name=os.environ["DOCUMENT_INDEX_NAME"], embedding=embeddings
)
tavily_map = TavilyMap(max_depth=5, max_breadth=20, limit=1000)
tavily_extract = TavilyExtract()


def chunk(urls: List[str], chunk_size: int = 20) -> List[List[str]]:
    """Split a list of URLs into batches for Tavily extract."""
    return [urls[i : i + chunk_size] for i in range(0, len(urls), chunk_size)]


async def index_documents_async(documents: List[Document], batch_size: int = 50):
    """Process documents in batches asynchronously."""
    log_header("VECTOR STORAGE PHASE")
    log_info(
        f"📚 VectorStore Indexing: Preparing to add {len(documents)} documents to vector store",
        Colors.DARKCYAN,
    )

    # Create batches
    batches = [
        documents[i : i + batch_size] for i in range(0, len(documents), batch_size)
    ]

    log_info(
        f"📦 VectorStore Indexing: Split into {len(batches)} batches of {batch_size} documents each"
    )

    # Process all batches concurrently
    async def add_batch(batch: List[Document], batch_num: int):
        try:
            await vectorstore.aadd_documents(batch)
            log_success(
                f"VectorStore Indexing: Successfully added batch {batch_num}/{len(batches)} ({len(batch)} documents)"
            )
        except Exception as e:
            log_error(f"VectorStore Indexing: Failed to add batch {batch_num} - {e}")
            return False
        return True

    # Process batches concurrently
    tasks = [add_batch(batch, i + 1) for i, batch in enumerate(batches)]
    results = await asyncio.gather(*tasks, return_exceptions=True)

    # Count successful batches
    successful = sum(1 for result in results if result is True)

    if successful == len(batches):
        log_success(
            f"VectorStore Indexing: All batches processed successfully! ({successful}/{len(batches)})"
        )
    else:
        log_warning(
            f"VectorStore Indexing: Processed {successful}/{len(batches)} batches successfully"
        )


async def main():
    """Main async function to orchestrate the entire process."""
    log_header("DOCUMENTATION INGESTION PIPELINE")

    # Phase 1: map the site to discover its URLs
    log_info(
        "🗺️  TavilyMap: Mapping URLs from https://python.langchain.com/",
        Colors.PURPLE,
    )
    site_map = tavily_map.invoke({"url": "https://python.langchain.com/"})
    if site_map.get("error"):
        log_error(f"TavilyMap: {site_map['error']}")
        return
    urls = site_map["results"]
    log_success(f"TavilyMap: Found {len(urls)} URLs")

    # Phase 2: extract the content of the URLs in batches of 20
    url_batches = chunk(urls, 20)
    log_info(
        f"📄 TavilyExtract: Extracting {len(urls)} URLs in {len(url_batches)} batches",
        Colors.PURPLE,
    )
    semaphore = asyncio.Semaphore(3)  # limit concurrent extract calls

    async def extract_batch(batch: List[str]):
        async with semaphore:
            return await tavily_extract.ainvoke(
                {"urls": batch, "extract_depth": "advanced"}
            )

    batch_results = await asyncio.gather(*[extract_batch(b) for b in url_batches])

    all_docs = []
    for batch_result in batch_results:
        if batch_result.get("error"):
            log_error(f"TavilyExtract: {batch_result['error']}")
            continue
        for item in batch_result["results"]:
            if not item.get("raw_content"):
                continue
            all_docs.append(
                Document(
                    page_content=item["raw_content"],
                    metadata={"source": item["url"]},
                )
            )
    log_success(f"TavilyExtract: Extracted {len(all_docs)} documents")

    # Split documents into chunks
    log_header("DOCUMENT CHUNKING PHASE")
    log_info(
        f"✂️  Text Splitter: Processing {len(all_docs)} documents with 4000 chunk size and 200 overlap",
        Colors.YELLOW,
    )
    text_splitter = RecursiveCharacterTextSplitter(chunk_size=4000, chunk_overlap=200)
    splitted_docs = text_splitter.split_documents(all_docs)
    log_success(
        f"Text Splitter: Created {len(splitted_docs)} chunks from {len(all_docs)} documents"
    )

    # Process documents asynchronously
    await index_documents_async(splitted_docs, batch_size=500)

    log_header("PIPELINE COMPLETE")
    log_success("🎉 Documentation ingestion pipeline finished successfully!")
    log_info("📊 Summary:", Colors.BOLD)
    log_info(f"   • URLs mapped: {len(urls)}")
    log_info(f"   • Documents extracted: {len(all_docs)}")
    log_info(f"   • Chunks created: {len(splitted_docs)}")


if __name__ == "__main__":
    asyncio.run(main())
