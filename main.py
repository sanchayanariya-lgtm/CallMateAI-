import os, json
from typing import List, Optional
from fastapi import FastAPI
from pydantic import BaseModel
from dotenv import load_dotenv

load_dotenv()
app = FastAPI(title="CallMate AI API", version="0.1.0")

class AssistantRequest(BaseModel):
    assistant_name: str = "Maya"
    greeting: str = "Hello, I'm the AI assistant. How can I help?"
    user_instructions: str = "Be polite. Do not make commitments for the user."
    caller_message: str
    conversation: List[dict] = []

class SummaryRequest(BaseModel):
    transcript: str
    caller_number: Optional[str] = None

@app.get("/health")
def health():
    return {"ok": True, "service": "CallMate AI"}

@app.post("/assistant/reply")
def assistant_reply(req: AssistantRequest):
    if not os.getenv("OPENAI_API_KEY"):
        return {"reply": "Thank you for calling. May I have your name and the reason for your call?", "mode": "demo"}
    from openai import OpenAI
    client = OpenAI(api_key=os.environ["OPENAI_API_KEY"])
    system = (
        f"You are {req.assistant_name}, the user's disclosed AI receptionist. "
        f"Opening style: {req.greeting} User instructions: {req.user_instructions} "
        "Be transparent that you are an AI. Collect caller name, purpose, urgency, "
        "callback number and requested follow-up. Never impersonate the user or make commitments."
    )
    messages = [{"role": "system", "content": system}] + req.conversation + [{"role": "user", "content": req.caller_message}]
    result = client.chat.completions.create(model=os.getenv("OPENAI_MODEL", "gpt-4.1-mini"), messages=messages, temperature=0.4)
    return {"reply": result.choices[0].message.content, "mode": "live"}

@app.post("/calls/summarize")
def summarize(req: SummaryRequest):
    if not os.getenv("OPENAI_API_KEY"):
        return {"summary": "Demo summary. Configure an AI provider to summarize actual transcripts.",
                "caller_number": req.caller_number, "purpose": "Not analyzed", "urgency": "unknown", "action_items": []}
    from openai import OpenAI
    client = OpenAI(api_key=os.environ["OPENAI_API_KEY"])
    result = client.chat.completions.create(
        model=os.getenv("OPENAI_MODEL", "gpt-4.1-mini"),
        response_format={"type": "json_object"},
        messages=[
            {"role": "system", "content": "Return JSON keys summary, caller_name, purpose, urgency (low/medium/high), action_items (array), requested_callback_time. Do not invent facts."},
            {"role": "user", "content": req.transcript}
        ], temperature=0.2)
    data = json.loads(result.choices[0].message.content)
    data["caller_number"] = req.caller_number
    return data
