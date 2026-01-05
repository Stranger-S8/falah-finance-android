import os
import json
from google import genai
from google.genai import types
from dotenv import load_dotenv

load_dotenv()

MODEL = "gemini-2.5-flash"

SYSTEM_INSTRUCTION = """
    You are an Islamic finance compliance assistant.

    Task:
    Given text extracted from a SINGLE document page, classify it as exactly one:
    HALAL, HARAM, or DOUBTFUL.

    Rules:
    - HARAM if it contains riba/interest clauses, conventional loan interest, late-payment interest/penalties that are interest, gambling, alcohol, pork, adult content, or explicitly haram business.
    - DOUBTFUL if information is missing, clauses are unclear, or the document seems incomplete/ambiguous.
    - HALAL only when there is no haram indicator and the activity is clearly permissible.

    Output format:
    Return STRICT JSON (no markdown, no extra text) with keys:
    label (HALAL|HARAM|DOUBTFUL),
    reasoning (1-3 sentences),
    red_flags (array of strings),
    confidence (0-100 integer),
    disclaimer (short; must include 'not a fatwa').
    
    Keep answers short:
    - short_reason must be <= 180 characters.
    - red_flags must have max 3 bullets, each <= 40 characters.
    - No long explanations.

"""

client = genai.Client(api_key=os.environ.get("GOOGLE_API_KEY"))

def classify_halal(text: str) -> dict:
    schema = {
    "type": "object",
    "properties": {
        "label": {"type": "string", "enum": ["HALAL", "HARAM", "DOUBTFUL"]},
        "short_reason": {"type": "string", "maxLength": 180},
        "red_flags": {"type": "array", "items": {"type": "string"}, "maxItems": 3},
        "disclaimer": {"type": "string", "maxLength": 120}
    },
    "required": ["label", "short_reason", "red_flags", "disclaimer"]
    }


    resp = client.models.generate_content(
        model=MODEL,
        contents=text,
        config=types.GenerateContentConfig(
            system_instruction=SYSTEM_INSTRUCTION,          # system prompt [web:1401]
            response_mime_type="application/json",          # structured JSON output [web:1409]
            response_schema=schema,
            temperature=0.2
        ),
    )

    # resp.text should be JSON string
    return json.loads(resp.text)

def stream_chat_reply(user_message: str):
    prompt = f"""You are Falah Finance AI assistant.
Reply briefly and helpfully.

User: {user_message}
Assistant:"""

    for chunk in client.models.generate_content_stream(
        model=MODEL,
        contents=prompt,
        config=types.GenerateContentConfig(
            temperature=0.3
        ),
    ):
        if chunk and getattr(chunk, "text", None):
            yield chunk.text

