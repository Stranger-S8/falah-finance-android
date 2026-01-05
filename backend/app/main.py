from fastapi import Depends, FastAPI, UploadFile, File, HTTPException
from dotenv import load_dotenv
from fastapi.middleware.cors import CORSMiddleware
from fastapi import WebSocket, WebSocketDisconnect
import asyncio
import json
from gemini_client import stream_chat_reply
from app.api.auth import get_current_user

import fitz  # PyMuPDF

from gemini_client import classify_halal  # <-- add this file in backend/

# Load environment variables from .env file
load_dotenv()

MAX_BYTES = 2 * 1024 * 1024  # 2 MB
MIN_TEXT_CHARS = 30

app = FastAPI(title="Falah Finance API", version="0.1.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],   # tighten later
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/v1/health")
def health():
    return {"status": "ok"}

@app.get("/v1/me")
def me(user: dict = Depends(get_current_user)):
    return {
        "uid": user.get("uid"),
        "email": user.get("email"),
        "firebase": True
    }

@app.post("/v1/analyze-document")
async def analyze_document(file: UploadFile = File(...)):
    if not file.filename:
        raise HTTPException(status_code=400, detail="No file name")

    content = await file.read()
    if len(content) == 0:
        raise HTTPException(status_code=400, detail="Empty file")
    if len(content) > MAX_BYTES:
        raise HTTPException(status_code=413, detail="File too large")

    filename = file.filename.lower()
    if not filename.endswith(".pdf"):
        raise HTTPException(status_code=400, detail="Only PDF supported in this version")

    # Extract first page text
    try:
        doc = fitz.open(stream=content, filetype="pdf")
        if doc.page_count < 1:
            raise HTTPException(status_code=400, detail="PDF has no pages")

        page0 = doc.load_page(0)
        extracted_text = page0.get_text().strip()
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"PDF read failed: {str(e)}")

    if len(extracted_text) < MIN_TEXT_CHARS:
        raise HTTPException(status_code=400, detail="Could not extract enough text from first page")

    # Call Gemini (with system instruction inside gemini_client.py)
    try:
        result = classify_halal(extracted_text)
        # optional: include preview for debugging (remove in production)
        result["extracted_preview"] = extracted_text[:800]
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Gemini call failed: {str(e)}")

@app.websocket("/ws/chat")
async def ws_chat(websocket: WebSocket):
    await websocket.accept()
    try:
        while True:
            raw = await websocket.receive_text()
            data = json.loads(raw)
            user_msg = (data.get("message") or "").strip()
            if not user_msg:
                await websocket.send_text(json.dumps({"type": "error", "value": "Empty message"}))
                continue

            # stream model output to client
            await websocket.send_text(json.dumps({"type": "status", "value": "thinking"}))

            for delta in stream_chat_reply(user_msg):
                await websocket.send_text(json.dumps({"type": "delta", "value": delta}))

            await websocket.send_text(json.dumps({"type": "done"}))

    except WebSocketDisconnect:
        return
    except Exception as e:
        await websocket.send_text(json.dumps({"type": "error", "value": str(e)}))
