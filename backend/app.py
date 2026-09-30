"""Minimal HTTPS-behind-a-reverse-proxy GlitchToDo accountability API."""
import os
import re
from flask import Flask, jsonify, request
import requests
from dotenv import load_dotenv

load_dotenv()
app = Flask(__name__)
MAX_BODY = 8_192
SAFE_TYPES = {"XP_LOSS": (0, 10), "REFLECTION": (0, 0), "NONE": (0, 0)}

SYSTEM = """You are the GlitchToDo Accountability Coach. Be concise, respectful and encouraging. Never shame or threaten. Never recommend physical punishment, dangerous behavior, financial punishment, sleep deprivation, or food restriction. Discuss only verified task/routine data supplied by the application. Never invent history, change database state, or request actions. Select only safe virtual consequences. Return JSON with message, consequence {type, amount}, streak_action (RESET or KEEP), encouragement."""

def validate_body(data):
    if not isinstance(data, dict):
        raise ValueError("Expected JSON object")
    title = data.get("task_title")
    kind = data.get("type")
    status = data.get("status")
    if not isinstance(title, str) or not title.strip() or len(title) > 160:
        raise ValueError("Invalid task_title")
    if kind not in ("task", "routine") or status != "missed":
        raise ValueError("Invalid type or status")
    values = {}
    for name, maximum in (("streak", 100000), ("missed_count", 100000), ("xp", 10000000)):
        value = data.get(name, 0)
        if isinstance(value, bool) or not isinstance(value, int) or value < 0 or value > maximum:
            raise ValueError("Invalid " + name)
        values[name] = value
    return {"task_title": title.strip(), "type": kind, "status": status, **values}

def safe_response(obj):
    if not isinstance(obj, dict):
        raise ValueError("AI response must be an object")
    message = obj.get("message")
    encouragement = obj.get("encouragement")
    consequence = obj.get("consequence")
    if not isinstance(message, str) or not 1 <= len(message) <= 500:
        raise ValueError("Invalid message")
    if not isinstance(encouragement, str) or len(encouragement) > 240:
        raise ValueError("Invalid encouragement")
    if not isinstance(consequence, dict) or consequence.get("type") not in SAFE_TYPES:
        raise ValueError("Invalid consequence")
    amount = consequence.get("amount")
    low, high = SAFE_TYPES[consequence["type"]]
    if isinstance(amount, bool) or not isinstance(amount, int) or not low <= amount <= high:
        raise ValueError("Invalid consequence amount")
    streak_action = obj.get("streak_action")
    if streak_action not in ("RESET", "KEEP"):
        raise ValueError("Invalid streak_action")
    return {"message": message, "consequence": {"type": consequence["type"], "amount": amount}, "streak_action": streak_action, "encouragement": encouragement}

@app.post("/api/v1/accountability")
def accountability():
    if request.content_length and request.content_length > MAX_BODY:
        return jsonify(error="Request too large"), 413
    try:
        data = validate_body(request.get_json(silent=False))
    except (ValueError, Exception) as exc:
        return jsonify(error="Invalid request", detail=str(exc)[:120]), 400
    key = os.getenv("GROQ_API_KEY")
    if not key:
        return jsonify(error="Accountability service unavailable"), 503
    base = os.getenv("GROQ_BASE_URL", "https://api.groq.com/openai/v1").rstrip("/")
    if not base.startswith("https://"):
        return jsonify(error="Backend requires an HTTPS Groq endpoint"), 500
    model = os.getenv("GROQ_MODEL", "openai/gpt-oss-120b")
    timeout = max(2, min(int(os.getenv("GROQ_TIMEOUT", "30")), 120))
    prompt = "Verified record: " + str(data) + ". Return only the required JSON object. Choose XP_LOSS amount 5 at most, REFLECTION amount 0, or NONE amount 0."
    try:
        response = requests.post(base + "/chat/completions", headers={"Authorization": "Bearer " + key}, json={"model": model, "temperature": 0.4, "response_format": {"type": "json_object"}, "messages": [{"role": "system", "content": SYSTEM}, {"role": "user", "content": prompt}]}, timeout=timeout)
        response.raise_for_status()
        raw = response.json()["choices"][0]["message"]["content"]
        import json
        result = safe_response(json.loads(raw))
        return jsonify(result)
    except Exception:
        app.logger.warning("Accountability provider failed")
        return jsonify(error="Accountability service unavailable"), 502

if __name__ == "__main__":
    # For local development only. Production must terminate TLS at a trusted proxy.
    app.run(host="127.0.0.1", port=int(os.getenv("PORT", "8080")))
