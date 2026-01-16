import uvicorn
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
import requests

app = FastAPI(title="SmartCampus AI Service")

# Data Models
class ChatRequest(BaseModel):
    query: str
    history: List[Dict[str, str]] = []
    user_tags: Optional[str] = None

class ChatResponse(BaseModel):
    response: str
    action: Optional[str] = None
    params: Optional[Dict[str, Any]] = None

# Ollama Configuration
OLLAMA_API_URL = "http://localhost:11434/api/generate"
OLLAMA_MODEL = "llama3" # Or any model user has pulled

# Mock RAG Function
def search_knowledge_base(query: str) -> str:
    # Dummy implementation
    if "library" in query.lower():
        return "The library is open from 8 AM to 10 PM. Resources on 3rd floor."
    return ""

def call_ollama(prompt: str) -> str:
    try:
        payload = {
            "model": OLLAMA_MODEL,
            "prompt": prompt,
            "stream": False
        }
        resp = requests.post(OLLAMA_API_URL, json=payload)
        resp.raise_for_status()
        return resp.json().get("response", "")
    except Exception as e:
        print(f"Ollama Error: {e}")
        return "Sorry, my brain (Ollama) is currently offline."

# Tool Logic
def check_intent(query: str):
    query_lower = query.lower()
    if "book" in query_lower or "reserve" in query_lower or "预约" in query_lower:
        return "booking"
    if "leave" in query_lower or "sick" in query_lower or "请假" in query_lower or "病假" in query_lower:
        return "leave"
    if "repair" in query_lower or "fix" in query_lower or "报修" in query_lower or "故障" in query_lower:
        return "repair"
    if "schedule" in query_lower or "class" in query_lower or "课表" in query_lower or "上课" in query_lower:
        return "schedule"
    if "list" in query_lower or "available" in query_lower or "asset" in query_lower or "find" in query_lower or "查看" in query_lower or "查询" in query_lower:
        return "query_asset"
    return None

@app.post("/api/chat", response_model=ChatResponse)
async def chat(request: ChatRequest):
    query = request.query
    history = request.history
    
    # 1. Check for basic tools (keyword based for now, can be upgraded to LLM fn calling)
    intent = check_intent(query)
    
    if intent == "booking":
        return ChatResponse(
            response="没问题，正在为您发起预约申请（需经由您的专业教师审批）...",
            action="submit_workflow",
            params={"type": "booking", "reason": query, "title": "资源预约申请"}
        )
    
    if intent == "leave":
        return ChatResponse(
            response="收到，正在为您办理请假手续。该申请将发送给您的班主任审批。",
            action="submit_workflow",
            params={"type": "leave", "reason": query, "title": "请假申请"}
        )
        
    if intent == "repair":
        return ChatResponse(
            response="收到报修请求，正在为您创建工单...",
            action="submit_workflow",
            params={"type": "repair", "reason": query, "title": "故障报修"}
        )
        
    if intent == "schedule":
         return ChatResponse(
            response="您的课表如下：\n周一：高等数学 (1-2节)\n周二：大学英语 (3-4节)\n周三：计算机组成原理 (5-6节)\n周四：空闲\n周五：体育 (3-4节)",
            action=None,
            params={}
        )

    if intent == "query_asset":
        return ChatResponse(
            response="正在为您查询可用资源...",
            action="query_asset",
            params={}
        )

    # 2. RAG Retrieval
    context = search_knowledge_base(query)
    
    # 3. Construct Prompt
    system_prompt = "你是一个智慧校园AI助手。请用中文回答所有问题。"
    if context:
        system_prompt += f"\n相关信息: {context}"
    
    full_prompt = f"{system_prompt}\n用户: {query}\n助手:"
    
    # 4. Call LLM
    llm_response = call_ollama(full_prompt)
    
    return ChatResponse(response=llm_response)

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
