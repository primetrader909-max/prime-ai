
import os
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from openai import OpenAI

app = FastAPI(title="PRIME AI Backend")

class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=4000)

@app.get("/")
def home():
    return {"status": "PRIME AI backend is running"}

@app.post("/chat")
def chat(data: ChatRequest):
    api_key = os.getenv("OPENAI_API_KEY")

    if not api_key:
        raise HTTPException(
            status_code=500,
            detail="Server API key is not configured"
        )

    try:
        client = OpenAI(api_key=api_key)

        response = client.responses.create(
            model="gpt-4.1-mini",
            input=data.message
        )

        return {"reply": response.output_text}

    except Exception:
        raise HTTPException(
            status_code=502,
            detail="AI request failed. Check server logs and API settings."
        )
