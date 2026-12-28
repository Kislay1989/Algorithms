import os

from dotenv import load_dotenv
from langchain_core.prompts import ChatPromptTemplate
from langchain_openai import ChatOpenAI, OpenAIEmbeddings
from langchain_pinecone import PineconeVectorStore
from langchain_core.output_parsers import StrOutputParser
from langchain_core.runnables import RunnablePassthrough

load_dotenv()


def retrieval(question:str):
    embeddings = OpenAIEmbeddings()
    llm = ChatOpenAI(temperature=0, model="gpt-5.4-nano")

    vectorstore = PineconeVectorStore(
        index_name=os.environ["INDEX_NAME"], embedding=embeddings
    )

    retriever = vectorstore.as_retriever(search_kwargs={"k": 3})
    prompt_template = ChatPromptTemplate.from_template(
        """
        Answer the question based only on the following context:
        {context}
        Question: {question}
        Provide a detailed answer:
        """
    )

    docs = retriever.invoke(question)
    context = "\n\n".join(d.page_content for d in docs)
    retrieval_chain = (
        prompt_template
        | llm
        | StrOutputParser()
    )

    return retrieval_chain.invoke({"context": context, "question": question})

if __name__ == "__main__":
    print("Retrieving...")

    query = "what is pinecone in machine learning"
    response = retrieval(query)
    print(f"Response is - {response}")