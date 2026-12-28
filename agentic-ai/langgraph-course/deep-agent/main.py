from dotenv import load_dotenv
from deepagents import create_deep_agent
from langchain_tavily import TavilySearch

load_dotenv()

search = TavilySearch(max_results=3)

critic = {
    "name": "critic",
    "description": "Reviews a draft report for gaps and unsupported claims.",
    "system_prompt": "You are a strict reviewer. List missing points and weak claims.",
}

agent = create_deep_agent(
    model="openai:gpt-5.4-nano",
    tools=[search],
    system_prompt=(
        "You are a research assistant. Plan first, search for facts, "
        "draft a report, ask the critic to review it, then revise. Cite URLs."
    ),
    subagents=[critic],
)

if __name__ == "__main__":
    result = agent.invoke(
        {"messages": [{"role": "user", "content": "Compare stdio and Streamable HTTP in MCP."}]},
        config={"recursion_limit": 50},
    )
    print(result["messages"][-1].text)
