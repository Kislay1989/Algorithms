from unittest import result

from dotenv import load_dotenv
from langchain.chat_models import init_chat_model
from langchain_core.prompts import PromptTemplate
from langchain_core.runnables import chain
from langchain_openai import ChatOpenAI
from langchain_ollama import ChatOllama
from langchain_tavily import TavilySearch
from tavily import TavilyClient
from langchain.agents import create_agent
from langchain.tools import tool
from langchain_core.messages import HumanMessage, SystemMessage, ToolMessage
from typing import List
from pydantic import BaseModel, Field
from langsmith import traceable

load_dotenv()

MAX_ITERATIONS = 10

@tool
def get_product_price(product: str) -> float:
    """Look up the price of a product in the catalog"""
    print(f"Looking up price for {product}")
    prices = {"laptop": 1300, "headphones": 500, "keyboard": 600}
    return prices.get(product.lower(), 0)


@tool
def apply_discount(price: float, discount_tier: str) -> float:
    """Apply a discount tier (bronze, silver or gold) to a price and return the final price"""
    print(f"Applying {discount_tier} discount to {price}")
    discounts = {"bronze": 5, "silver": 10, "gold": 20}
    discount = discounts.get(discount_tier.lower(), 0)
    return round(price * (1 - discount / 100), 2)

@traceable(name="LangChain Agent Loop")
def run_agent(question:str):
    tools = [get_product_price, apply_discount]
    tools_dict = {t.name: t for t in tools}

    llm = init_chat_model("ollama:qwen3:1.7b", temperature=0)
    llm_with_tools = llm.bind_tools(tools)

    messages = [
        SystemMessage(
            content=(
                "You are a helpful shopping assistant. "
                "You have a product price lookup tool and a discount tool.\n"
                "Rules:\n"
                "1. Always call get_product_price to get a price. Never guess it.\n"
                "2. Call apply_discount only after you have the price, "
                "and pass it the exact price returned.\n"
                "3. Never calculate the discount yourself.\n"
                "4. If the user gives no discount tier, ask which one to use."
            )
        ),
        HumanMessage(content=question),
    ]

    for iteration in range(1, MAX_ITERATIONS +1):
        print(f"---Iteration {iteration} ---")
        ai_message = llm_with_tools.invoke(messages)
        tool_calls = ai_message.tool_calls
        if not tool_calls:
            print("Final Answer")
            return ai_message.content

        tool_call = tool_calls[0]
        tool_name = tool_call.get("name")
        tool_args = tool_call.get("args", {})
        tool_call_id = tool_call.get("id")

        print(f"Tool Selected - {tool_name} with args: {tool_args}")

        tool_to_use = tools_dict.get(tool_name)
        if tool_to_use is None:
            raise ValueError(f"Tool {tool_name} not found")

        observation = tool_to_use.invoke(tool_args)
        print(f"Tool Result - {observation}")

        messages.append(ai_message)
        messages.append(
            ToolMessage(content=str(observation), tool_call_id=tool_call_id)
        )

    print("ERROR: Max iterations reached without a final answer")
    return None


def main():
    """
    This method does two things using two agents:
        1. Price agent: gets the price of a product
        2. Discount agent: gets the discount associated with the product
    """

    response = run_agent("What is the price of a laptop after gold discount ?")
    print(response)



if __name__ == "__main__":
    main()
